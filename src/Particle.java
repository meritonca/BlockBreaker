import java.awt.*;

public class Particle {
    public double x, y, vx, vy;
    public int life;
    public Color color;

    public Particle(double x, double y, double vx, double vy, int life, Color color){
        this.x = x; this.y = y; this.vx = vx; this.vy = vy; this.life = life; this.color = color;
    }

    public void update(){ x+=vx; y+=vy; life--; }

    public void draw(Graphics2D g){ g.setColor(color); g.fillOval((int)x, (int)y, 4, 4); }

    public boolean isDead(){ return life <= 0; }
}
