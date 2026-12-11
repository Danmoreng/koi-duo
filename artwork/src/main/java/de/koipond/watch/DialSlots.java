package de.koipond.watch;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** The editor needs distinct, non-overlapping hit regions for each style.
 *  Native WFF 5 ListOptions enable just the four slots of the current style. */
final class DialSlots {
    private static final String FITBIT = "com.fitbit.FitbitMobile/";
    private static final String FITNESS = FITBIT + "com.fitbit.complications.offloadable.";
    private static final String DISTANCE = FITBIT + "com.google.android.wearable.fitbit.mainapp.complications.offloadable.distance.";
    // Keep IDs stable across updates. Angles start at twelve and increase clockwise.
    record Slot(int id, String label, int start, int compactIcon, String provider, String fallback) {
        boolean right() { return start < 180; }
        boolean bottom() { return start == 90 || start == 180; }
        int cx() { return right() ? 0 : 240; }
        int cy() { return bottom() ? 0 : 240; }

        String policy(boolean edge) {
            String type = edge ? "RANGED_VALUE" : "SHORT_TEXT";
            String primary = provider == null ? "" : "primaryProvider=\"" + provider + "\" primaryProviderType=\"" + type + "\" ";
            // There is no system distance provider. Never infer km from steps.
            String systemType = switch (fallback) {
                case "EMPTY" -> "EMPTY";
                case "WATCH_BATTERY" -> type;
                default -> "SHORT_TEXT";
            };
            return "<DefaultProviderPolicy " + primary + "defaultSystemProvider=\"" + fallback
                    + "\" defaultSystemProviderType=\"" + systemType + "\" />";
        }

        String render(boolean edge, String content) {
            int side = edge ? 240 : 88;
            int x = edge ? 240-cx() : cardX()-44;
            int y = edge ? 240-cy() : cardY()-44;
            // Both edge layouts share the same provider, ID and editor hit region.
            int low = start+4;
            int high = start+86;
            String bounds = edge
                    ? "<BoundingArc centerX=\"" + cx() + "\" centerY=\"" + cy() + "\" width=\"480\" height=\"480\" thickness=\"58\" startAngle=\"" + low + "\" endAngle=\"" + high + "\" />"
                    : "<BoundingOval x=\"0\" y=\"0\" width=\"88\" height=\"88\" />";
            return String.format(java.util.Locale.ROOT, """
                    <ComplicationSlot slotId="%d" displayName="%s" x="%d" y="%d" width="%d" height="%d"
                                      supportedTypes="%s" isCustomizable="TRUE">
                        %s
                        %s
                        <Variant mode="AMBIENT" target="alpha" value="178" />
                        <Complication type="EMPTY" />
                    %s</ComplicationSlot>
                    """, edge ? id : id+4, label, x, y, side, side,
                    edge ? "RANGED_VALUE SHORT_TEXT EMPTY" : "SHORT_TEXT EMPTY",
                    bounds, policy(edge), content.indent(4));
        }

        String valueTemplate(boolean ranged) {
            String value = ranged
                    ? "textLength([COMPLICATION.TEXT]) > 0 ? [COMPLICATION.TEXT] : numberFormat(&quot;0.##&quot;, [COMPLICATION.RANGED_VALUE_VALUE])"
                    : "[COMPLICATION.TEXT]";
            String field = "<Parameter expression=\"" + value + "\" />";
            if (id!=3) return "<Template>%s" + field + "</Template>";
            // Fitbit supplies a localized number. If another provider already includes
            // the unit, keep its text. The user can disable the suffix when reassigning.
            String suffix = "[CONFIGURATION.km] == &quot;TRUE&quot; &amp;&amp; "
                    + "(textLength([COMPLICATION.TEXT]) &lt; 2 || subText([COMPLICATION.TEXT], "
                    + "textLength([COMPLICATION.TEXT])-2, textLength([COMPLICATION.TEXT])) != &quot;km&quot;) "
                    + "? &quot; km&quot; : &quot;&quot;";
            return "<Template>%s%s" + field + "<Parameter expression=\"" + suffix + "\" /></Template>";
        }

        // Reflect the tracks across the dial and keep the lower labels upright.
        int direction() { return right()==bottom() ? 1 : -1; }
        int icon() { return start + (direction()==1 ? 16 : 74); }
        int trackFrom() { return icon() + direction()*7; }
        int trackTo() { return trackFrom() + direction()*25; }
        int labelAngle() { return icon() + direction()*50; }
        int textFrom(boolean bars) {
            return bars ? labelAngle() + (bottom() ? 15 : -15) : compactIcon + (bottom() ? -4 : 4);
        }
        int textTo(boolean bars) {
            return textFrom(bars) + (bottom() ? -1 : 1) * (bars ? 30 : 27);
        }
        int cardX() { return right() ? 294 : 186; }
        int cardY() { return bottom() ? 338 : 152; }

        String edgeLayout(String template, String bars, String mask, boolean ranged) {
            boolean expanded = !bars.isEmpty();
            int size = expanded ? 26 : 20;
            double radians = Math.toRadians(expanded ? icon() : compactIcon);
            int x = cx()-size/2+(int)Math.round(RADIUS*Math.sin(radians));
            int y = cy()-size/2-(int)Math.round(RADIUS*Math.cos(radians));
            return template.replace("<!-- bars -->", inset(bars,4))
                    .replace("<!-- icon -->", inset(goldIcon(mask,x,y,size),4))
                    .replace("@group","Edge"+id+(expanded ? "Bars" : "Compact")+(ranged ? "Range" : "Text"))
                    .replace("<!-- value -->", valueTemplate(ranged))
                    .replace("@align",expanded ? "CENTER" : "START")
                    .replace("@fontSize",expanded ? "25" : "21")
                    .replace("@cx",String.valueOf(cx())).replace("@cy",String.valueOf(cy()))
                    .replace("@start",String.valueOf(start+12)).replace("@end",String.valueOf(start+78))
                    .replace("@from",String.valueOf(trackFrom())).replace("@to",String.valueOf(trackTo()))
                    .replace("@sweep",direction()==1 ? "CLOCKWISE" : "COUNTER_CLOCKWISE")
                    .replace("@textFrom",String.valueOf(textFrom(expanded)))
                    .replace("@textTo",String.valueOf(textTo(expanded)))
                    .replace("@reading",bottom() ? "COUNTER_CLOCKWISE" : "CLOCKWISE");
        }

        String edgeComplication(String template, String bars, String mask, boolean ranged) {
            String track = bars.replace("<!-- progress -->",ranged ? inset(PROGRESS,8) : "");
            return """
                    <Complication type="%s">
                        <Condition>
                            <Expressions>
                                <Expression name="expanded">[CONFIGURATION.arcs] == "TRUE"</Expression>
                            </Expressions>
                            <Compare expression="expanded">
                    %s        </Compare>
                            <Default>
                    %s        </Default>
                        </Condition>
                    </Complication>
                    """.formatted(ranged ? "RANGED_VALUE" : "SHORT_TEXT",
                    edgeLayout(template,track,mask,ranged).indent(12),
                    edgeLayout(template,"",mask,ranged).indent(12));
        }
    }

    // WFF has clamp(), but no max(). A tiny positive sweep leaves a round dot at
    // zero and avoids wrapping through a full turn if both angles would coincide.
    private static final String PROGRESS = """
            <Arc centerX="@cx" centerY="@cy" width="436" height="436" startAngle="@from" endAngle="@to" direction="@sweep">
                <Transform target="endAngle" value="@from + (@to - @from) * clamp(([COMPLICATION.RANGED_VALUE_VALUE] - [COMPLICATION.RANGED_VALUE_MIN]) / clamp([COMPLICATION.RANGED_VALUE_MAX] - [COMPLICATION.RANGED_VALUE_MIN], 0.001, 1000000000), 0.001, 1)" />
                <Stroke color="#FFDB94" thickness="8" cap="ROUND" />
            </Arc>""";

    private static String inset(String fragment, int spaces) {
        return fragment.indent(spaces).strip();
    }

    private static String goldIcon(String mask, int x, int y, int size) {
        return mask.replace("@x",String.valueOf(x)).replace("@y",String.valueOf(y))
                .replace("@size",String.valueOf(size));
    }

    static final int RADIUS = 218;
    static final java.util.List<Slot> SLOTS = java.util.List.of(
        new Slot(1,"upper_left",270,319,FITNESS+"steps.OffloadableStepsComplicationDataSourceService","STEP_COUNT"),
        new Slot(2,"upper_right",0,20,null,"WATCH_BATTERY"),
        new Slot(3,"lower_right",90,164,DISTANCE+"OffloadableDistanceComplicationDataSourceService","EMPTY"),
        new Slot(4,"lower_left",180,218,FITNESS+"heartrate.OffloadableHeartRateComplicationDataSourceService","HEART_RATE")
    );

    static String render(Path dir) throws IOException {
        String edge = Files.readString(dir.resolve("edge.xml"));
        String bars = Files.readString(dir.resolve("bars.xml"));
        String mask = Files.readString(dir.resolve("gold-icon.xml"));
        String card = Files.readString(dir.resolve("complication.xml"))
                .replace("<!-- icon -->",inset(goldIcon(mask,31,15,26),12));
        StringBuilder xml = new StringBuilder();
        for (Slot slot : SLOTS) {
            xml.append(slot.render(true,slot.edgeComplication(edge,bars,mask,true)
                    + slot.edgeComplication(edge,bars,mask,false)));
        }
        for (Slot slot : SLOTS) {
            xml.append(slot.render(false,card.replace("@group","Card"+slot.id)
                    .replace("<!-- value -->",slot.valueTemplate(false))));
        }
        return xml.toString().indent(8).strip();
    }
}
