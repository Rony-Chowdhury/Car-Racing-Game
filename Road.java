import java.awt.*;

public class Road {
    private static final int ROAD_LEFT  = 100;
    private static final int ROAD_RIGHT = 380;
    private static final int LANE_COUNT = 3;
    private static final int DASH_HEIGHT = 40;
    private static final int DASH_GAP    = 30;

    private int[] dashOffsets = new int[6]; // multiple dashes
    private int panelW, panelH;

    public Road(int panelW, int panelH) {
        this.panelW = panelW;
        this.panelH = panelH;
        for (int i = 0; i < dashOffsets.length; i++) {
            dashOffsets[i] = i * (DASH_HEIGHT + DASH_GAP);
        }
    }

    public void update(int speed) {
        for (int i = 0; i < dashOffsets.length; i++) {
            dashOffsets[i] += speed;
            if (dashOffsets[i] > panelH) {
                dashOffsets[i] -= dashOffsets.length * (DASH_HEIGHT + DASH_GAP);
            }
        }
    }

    public void draw(Graphics2D g2) {
        // Sky gradient
        GradientPaint sky = new GradientPaint(0, 0, new Color(10, 10, 30), 0, panelH, new Color(20, 20, 60));
        g2.setPaint(sky);
        g2.fillRect(0, 0, panelW, panelH);

        // Side grass / decoration
        g2.setColor(new Color(20, 80, 30));
        g2.fillRect(0, 0, ROAD_LEFT, panelH);
        g2.fillRect(ROAD_RIGHT, 0, panelW - ROAD_RIGHT, panelH);

        // Grass texture lines
        g2.setColor(new Color(25, 100, 35, 80));
        for (int y = 0; y < panelH; y += 20) {
            g2.drawLine(0, y, ROAD_LEFT, y);
            g2.drawLine(ROAD_RIGHT, y, panelW, y);
        }

        // Road surface
        g2.setColor(new Color(60, 60, 70));
        g2.fillRect(ROAD_LEFT, 0, ROAD_RIGHT - ROAD_LEFT, panelH);

        // Road surface gradient
        GradientPaint roadGrad = new GradientPaint(
            ROAD_LEFT, 0, new Color(65, 65, 75),
            ROAD_RIGHT, 0, new Color(55, 55, 65)
        );
        g2.setPaint(roadGrad);
        g2.fillRect(ROAD_LEFT, 0, ROAD_RIGHT - ROAD_LEFT, panelH);

        // Road borders (white lines)
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(4));
        g2.drawLine(ROAD_LEFT,  0, ROAD_LEFT,  panelH);
        g2.drawLine(ROAD_RIGHT, 0, ROAD_RIGHT, panelH);

        // Lane dividers (dashed yellow)
        int laneW = (ROAD_RIGHT - ROAD_LEFT) / LANE_COUNT;
        g2.setColor(new Color(255, 220, 0, 200));
        g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
            10, new float[]{DASH_HEIGHT, DASH_GAP}, 0));

        for (int lane = 1; lane < LANE_COUNT; lane++) {
            int lx = ROAD_LEFT + lane * laneW;
            // Draw dashes manually with offset
            for (int offset : dashOffsets) {
                g2.fillRect(lx - 1, offset - DASH_HEIGHT, 3, DASH_HEIGHT);
            }
        }
        g2.setStroke(new BasicStroke(1));
    }

    public int[] getLaneXPositions(int carWidth) {
        int laneW = (ROAD_RIGHT - ROAD_LEFT) / LANE_COUNT;
        int[] positions = new int[LANE_COUNT];
        for (int i = 0; i < LANE_COUNT; i++) {
            positions[i] = ROAD_LEFT + i * laneW + (laneW - carWidth) / 2;
        }
        return positions;
    }

    public int getRoadLeft()  { return ROAD_LEFT;  }
    public int getRoadRight() { return ROAD_RIGHT; }
}
