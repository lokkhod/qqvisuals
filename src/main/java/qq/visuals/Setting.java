package qq.visuals;

public class Setting {
    public final String name;
    public final String[] options;
    private final float min, max, step;
    public float value;

    public Setting(String name, float value, float min, float max, float step) {
        this.name = name; this.value = value; this.min = min; this.max = max; this.step = step; this.options = null;
    }

    public Setting(String name, String... options) {
        this.name = name; this.options = options; this.min = 0; this.max = options.length - 1; this.step = 1;
    }

    public void set(float v) { value = Math.max(min, Math.min(max, Math.round(v * 100) / 100f)); }

    public void change(int dir) {
        if (options != null) value = Math.floorMod((int) value + dir, options.length);
        else set(value + dir * step);
    }

    public String text() {
        if (options != null) return name + ": " + options[(int) value];
        return name + ": " + (value == (int) value ? "" + (int) value : "" + value);
    }
}
