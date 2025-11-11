import java.awt.*;

public class Paddle {
    public int x, y, width, height;

    public Paddle(int x, int y, int width){
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = 10;
    }

    public Rectangle getRect(){
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g){
        g.setColor(new Color(180,220,255));
        g.fillRoundRect(x, y, width, height, 10,10);
        g.setColor(Color.WHITE);
        g.drawRoundRect(x, y, width, height, 10,10);
    }
}
