import java.awt.*;

public class MapGenerator {
    public int[][] map;
    public int brickWidth, brickHeight, totalBricks;

    public MapGenerator(int rows, int cols){
        map = new int[rows][cols];
        for(int i=0;i<rows;i++)
            for(int j=0;j<cols;j++)
                map[i][j] = 1;
        totalBricks = rows * cols;
        brickWidth = 540 / cols;
        brickHeight = 180 / rows;
    }

    public void draw(Graphics2D g, Color c){
        for(int i=0;i<map.length;i++)
            for(int j=0;j<map[0].length;j++)
                if(map[i][j]>0){
                    int x=j*brickWidth+80, y=i*brickHeight+40, w=brickWidth-4, h=brickHeight-6;
                    g.setColor(c);
                    g.fillRect(x, y, w, h);
                    g.setColor(Color.DARK_GRAY);
                    g.setStroke(new BasicStroke(2));
                    g.drawRect(x, y, w, h);
                }
    }

    public void setBrickValue(int v, int r, int c){
        if(map[r][c]!=0 && v==0) totalBricks--;
        map[r][c] = v;
    }
}
