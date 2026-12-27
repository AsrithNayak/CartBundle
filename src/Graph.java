import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

/** Draws log-log graphs of the no-pair case from results/benchmark.csv. */
public class Graph {
    public static void main(String[] args) throws Exception {
        var rows = Files.readAllLines(Path.of("results/benchmark.csv")).stream()
                .skip(1).map(s -> s.split(",")).filter(r -> r[1].equals("no_pair")).toList();
        draw(rows, 3, "Time (ms)", "results/time.png");
        draw(rows, 4, "Pair comparisons", "results/comparisons.png");
    }

    static void draw(java.util.List<String[]> rows, int column, String title, String file) throws Exception {
        var image = new BufferedImage(900, 560, BufferedImage.TYPE_INT_RGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, 900, 560);
        var values = rows.stream().mapToDouble(r -> Math.log10(Double.parseDouble(r[column]))).summaryStatistics();
        double low = Math.floor(values.getMin()), high = Math.ceil(values.getMax());
        g.setColor(Color.BLACK);
        g.drawString(title + " vs number of products (no-pair case, log scales)", 100, 30);
        for (double e = low; e <= high; e++) {
            int y = y(e, low, high);
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(100, y, 860, y);
            g.setColor(Color.BLACK);
            g.drawString("10^" + (int) e, 50, y + 4);
        }
        for (int n : new int[] {1000, 10000, 50000, 100000, 500000}) g.drawString("" + n, x(n) - 18, 520);
        g.drawString("N", 470, 545);
        String[] methods = {"naive", "two_pointer"};
        Color[] colors = {Color.RED, Color.BLUE};
        for (int m = 0; m < 2; m++) {
            g.setColor(colors[m]);
            g.drawString(methods[m], 120, 60 + 20 * m);
            int px = -1, py = 0;
            for (var r : rows) {
                if (!r[2].equals(methods[m])) continue;
                int x = x(Integer.parseInt(r[0]));
                int y = y(Math.log10(Double.parseDouble(r[column])), low, high);
                g.fillOval(x - 4, y - 4, 8, 8);
                if (px >= 0) g.drawLine(px, py, x, y);
                px = x;
                py = y;
            }
        }
        ImageIO.write(image, "png", new File(file));
    }

    static int x(int n) { return (int) (120 + 720 * (Math.log10(n) - 3) / (Math.log10(500000) - 3)); }

    static int y(double v, double low, double high) { return (int) (490 - 400 * (v - low) / (high - low)); }
}
