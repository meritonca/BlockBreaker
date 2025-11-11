import java.awt.*;

public class Ball {
    public double x, y, vx, vy;
    public int radius;
    public boolean attached;

    public Ball(double x, double y, int radius, double vx, double vy, boolean attached){
        this.x = x; this.y = y;
        this.radius = radius;
        this.vx = vx; this.vy = vy;
        this.attached = attached;
    }

    public Rectangle getRect(){
        return new Rectangle((int)(x-radius),(int)(y-radius),radius*2,radius*2);
    }

    public void draw(Graphics2D g){
        g.setColor(Color.WHITE);
        g.fillOval((int)(x-radius),(int)(y-radius),radius*2,radius*2);
        g.setColor(Color.LIGHT_GRAY);
        g.drawOval((int)(x-radius),(int)(y-radius),radius*2,radius*2);
    }
}
