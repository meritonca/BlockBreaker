import java.awt.*;

public class PowerUp {
    public enum Type {EXPAND, MULTI, BOMB, HEART}

    public int x, y, size = 20;
    public double speed;
    public Type type;

    public PowerUp(int x, int y, Type type){
        this.x = x; this.y = y;
        this.type = type;
        speed = (type == Type.BOMB) ? 1.6 : 2.2;
    }

    public void draw(Graphics2D g){
        switch(type){
            case EXPAND:
                g.setColor(new Color(100,200,255));
                g.fillRoundRect(x, y, size, size/3, 4,4);
                g.setColor(Color.WHITE);
                g.drawRoundRect(x, y, size, size/3, 4,4);
                g.setFont(new Font("Arial", Font.BOLD, 10));
                g.drawString("P", x+size/2-4, y+size/3+10);
                break;
            case MULTI:
                g.setColor(new Color(180,255,180));
                int cx=x+size/2, cy=y+size/2, len=8;
                g.setStroke(new BasicStroke(3));
                g.drawLine(cx-len, cy, cx+len, cy);
                g.drawLine(cx, cy-len, cx, cy+len);
                g.setStroke(new BasicStroke(1));
                break;
            case BOMB:
                g.setColor(new Color(220,80,80));
                g.fillOval(x, y, size, size);
                g.setColor(Color.BLACK);
                g.drawOval(x, y, size, size);
                break;
            case HEART:
                g.setColor(Color.PINK);
                g.fillOval(x, y, size, size);
                g.setColor(Color.WHITE);
                g.drawOval(x, y, size, size);
                g.setFont(new Font("Arial", Font.BOLD, 12));
                g.drawString("♥", x+4, y+16);
                break;
        }
    }
}
