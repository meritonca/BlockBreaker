import java.awt.*;

public class Laser {
    public double x, y;
    public double vy = -8;
    public boolean active = true;

    public Laser(double x, double y){ this.x=x; this.y=y; }

    public void update(){ y+=vy; if(y<0) active=false; }

    public void draw(Graphics2D g){ g.setColor(Color.RED); g.fillRect((int)x-2,(int)y,4,15); }

    public Rectangle getRect(){ return new Rectangle((int)x-2,(int)y,4,15); }
}
