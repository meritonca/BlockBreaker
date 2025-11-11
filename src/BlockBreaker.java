import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;

public class BlockBreaker extends JPanel implements ActionListener, KeyListener {

    static final int WIDTH = 700, HEIGHT = 600;
    private Timer timer;
    private final int DELAY = 12;

    private int paddleX = 300, paddleWidth = 110;
    private final int PADDLE_HEIGHT = 10, PADDLE_SPEED = 14;

    private final ArrayList<Ball> balls = new ArrayList<>();
    private MapGenerator map;

    private final ArrayList<PowerUp> drops = new ArrayList<>();
    private final ArrayList<Particle> particles = new ArrayList<>();
    private final ArrayList<Laser> lasers = new ArrayList<>();
    private final Random rand = new Random();

    private boolean leftPressed = false, rightPressed = false;
    private boolean playing = false;
    private boolean laserReady = true;

    private int lives = 3, score = 0, level = 1, totalBricks;
    private int advanceCounter = -1;

    private final Color levelColor = new Color(66, 133, 244); // single color

    public BlockBreaker() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        initLevel(level);

        timer = new Timer(DELAY, this);
        timer.start();
    }

    private void initLevel(int lvl) {
        map = new MapGenerator(4 + lvl, 10);
        totalBricks = map.totalBricks;

        drops.clear();
        balls.clear();
        balls.add(new Ball(WIDTH/2, 500, 6, 0, 0, true));

        paddleX = WIDTH/2 - paddleWidth/2;
        playing = false;
        advanceCounter = -1;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.BLACK);
        g2.fillRect(0,0,WIDTH,HEIGHT);

        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(0,0,WIDTH,5);
        g2.fillRect(0,0,5,HEIGHT);
        g2.fillRect(WIDTH-5,0,5,HEIGHT);

        map.draw(g2, levelColor);

        g2.setColor(new Color(180,220,255));
        g2.fillRoundRect(paddleX, 540, paddleWidth, PADDLE_HEIGHT, 10,10);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(paddleX, 540, paddleWidth, PADDLE_HEIGHT, 10,10);

        for(Ball b : balls) b.draw(g2);
        for(PowerUp d : drops) d.draw(g2);
        for(Particle p : particles) p.draw(g2);
        for(Laser l : lasers) l.draw(g2);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        g2.drawString("Score: " + score, 12, 20);
        g2.drawString("Lives: " + lives, 140, 20);
        g2.drawString("Level: " + level + " / 3", 240, 20);

        if(lives<=0){
            g2.setFont(new Font("Arial", Font.BOLD, 40));
            g2.setColor(Color.RED);
            g2.drawString("GAME OVER", WIDTH/2-140, HEIGHT/2);
            g2.setFont(new Font("Arial", Font.PLAIN, 18));
            g2.setColor(Color.WHITE);
            g2.drawString("Press ENTER to restart", WIDTH/2-115, HEIGHT/2+30);
        } else if(advanceCounter>=0){
            g2.setFont(new Font("Arial", Font.BOLD, 32));
            g2.setColor(new Color(50,200,100));
            g2.drawString("Level " + level + " Complete!", WIDTH/2-160, HEIGHT/2);
        } else if(!playing && lives>0){
            g2.setFont(new Font("Arial", Font.PLAIN, 14));
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawString("Use ← → to move. SPACE to launch the ball. L to shoot laser.", WIDTH/2-200, 520);
        }
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if(leftPressed) paddleX = Math.max(6, paddleX-PADDLE_SPEED);
        if(rightPressed) paddleX = Math.min(WIDTH-paddleWidth-6, paddleX+PADDLE_SPEED);

        if(lives<=0){ repaint(); return; }

        if(totalBricks<=0){
            if(advanceCounter<0) advanceCounter = 80;
            else { advanceCounter--; if(advanceCounter==0){
                if(level<3){ level++; initLevel(level); }
                else { balls.clear(); playing=false; }
            }}
            repaint(); return;
        }

        // Move balls
        for(Iterator<Ball> it = balls.iterator(); it.hasNext(); ){
            Ball b = it.next();
            if(b.attached){
                b.x = paddleX + paddleWidth/2.0; b.y = 540 - b.radius - 2;
            } else {
                b.x+=b.vx; b.y+=b.vy;
                if(b.x-b.radius<6){ b.x=6+b.radius; b.vx=-b.vx; }
                if(b.x+b.radius>WIDTH-6){ b.x=WIDTH-6-b.radius; b.vx=-b.vx; }
                if(b.y-b.radius<6){ b.y=6+b.radius; b.vy=-b.vy; }

                Rectangle ballRect = b.getRect();
                Rectangle paddleRect = new Rectangle(paddleX,540,paddleWidth,PADDLE_HEIGHT);
                if(ballRect.intersects(paddleRect) && b.vy>0){
                    b.y=540-b.radius-1; b.vy=-Math.abs(b.vy);
                    double hit = ((b.x-paddleX)/(double)paddleWidth)-0.5;
                    b.vx += hit*6;
                    double sp = Math.sqrt(b.vx*b.vx+b.vy*b.vy);
                    double maxSp = 7.0+level*0.4;
                    if(sp>maxSp){ b.vx=b.vx/sp*maxSp; b.vy=b.vy/sp*maxSp; }
                }

                if(b.y-b.radius>HEIGHT) it.remove();
            }
        }

        if(balls.isEmpty()){
            lives--;
            if(lives>0){ balls.add(new Ball(WIDTH/2,500,6,0,0,true)); playing=false; paddleWidth=110; }
        }

        // Ball & bricks collision + particles
        A: for(Ball b : new ArrayList<>(balls)){
            if(b.attached) continue;
            Rectangle ballRect = b.getRect();
            for(int i=0;i<map.map.length;i++){
                for(int j=0;j<map.map[0].length;j++){
                    if(map.map[i][j]>0){
                        int bx=j*map.brickWidth+80, by=i*map.brickHeight+40;
                        int bw=map.brickWidth-2, bh=map.brickHeight-2;
                        Rectangle brickRect=new Rectangle(bx,by,bw,bh);
                        if(ballRect.intersects(brickRect)){
                            map.setBrickValue(0,i,j);
                            totalBricks--;
                            score+=10;

                            // particles
                            for(int k=0;k<15;k++){
                                double vx = rand.nextDouble()*6-3;
                                double vy = rand.nextDouble()*6-3;
                                particles.add(new Particle(b.x, b.y, vx, vy, 30, Color.YELLOW));
                            }

                            Rectangle inter = ballRect.intersection(brickRect);
                            if(inter.width>=inter.height) b.vy=-b.vy; else b.vx=-b.vx;

                            int chance = rand.nextInt(100);
                            if(chance<10) drops.add(new PowerUp(bx+bw/2-10,by+bh/2-10, PowerUp.Type.EXPAND));
                            else if(chance<18) drops.add(new PowerUp(bx+bw/2-10,by+bh/2-10, PowerUp.Type.MULTI));
                            else if(chance<25) drops.add(new PowerUp(bx+bw/2-10,by+bh/2-10, PowerUp.Type.HEART));
                            else if(chance<35) drops.add(new PowerUp(bx+bw/2-10,by+bh/2-10, PowerUp.Type.BOMB));

                            break A;
                        }
                    }
                }
            }
        }

        // Move drops
        for(Iterator<PowerUp> it = drops.iterator(); it.hasNext();){
            PowerUp p = it.next();
            p.y += p.speed;
            if(p.y > HEIGHT){
                it.remove();
                continue;
            }

            Rectangle pr = new Rectangle(p.x, p.y, p.size, p.size);
            Rectangle paddleRect = new Rectangle(paddleX, 540, paddleWidth, PADDLE_HEIGHT);
            if(pr.intersects(paddleRect)){
                switch(p.type){
                    case EXPAND:
                        paddleWidth = Math.min(260, paddleWidth + 40);
                        Timer shrinkTimer = new Timer(3500, ev -> {
                            paddleWidth = Math.max(110, paddleWidth - 40);
                        });
                        shrinkTimer.setRepeats(false);
                        shrinkTimer.start();
                        break;

                    case MULTI:
                        ArrayList<Ball> newBalls = new ArrayList<>();
                        for(Ball b: new ArrayList<>(balls)){
                            if(newBalls.size() >= 2) break;
                            if(b.attached){
                                b.attached = false;
                                b.vx = (rand.nextDouble()*6-3);
                                b.vy = -4 - rand.nextDouble()*2;
                            }
                            newBalls.add(new Ball(b.x, b.y, 6, (rand.nextDouble()*6-3), -4-rand.nextDouble()*2, false));
                        }
                        if(newBalls.isEmpty()){
                            newBalls.add(new Ball(paddleX + paddleWidth/2, 520, 6, -3, -4, false));
                            newBalls.add(new Ball(paddleX + paddleWidth/2, 520, 6, 3, -4, false));
                        }
                        balls.addAll(newBalls);
                        break;

                    case HEART:
                        lives++;
                        break;

                    case BOMB:
                        lives--;
                        balls.clear();
                        balls.add(new Ball(WIDTH/2, 500, 6, 0, 0, true));
                        paddleWidth = 110;
                        playing = false;
                        break;
                }
                it.remove();
            }
        }

        // Move particles
        for(Iterator<Particle> it = particles.iterator(); it.hasNext();){
            Particle p = it.next();
            p.update();
            if(p.isDead()) it.remove();
        }

        // Move lasers
        for(Iterator<Laser> it = lasers.iterator(); it.hasNext();){
            Laser l = it.next();
            l.update();
            Rectangle lr = l.getRect();
            boolean hit = false;
            A: for(int i=0;i<map.map.length;i++){
                for(int j=0;j<map.map[0].length;j++){
                    if(map.map[i][j]>0){
                        int bx=j*map.brickWidth+80, by=i*map.brickHeight+40, bw=map.brickWidth-2, bh=map.brickHeight-2;
                        Rectangle brickRect=new Rectangle(bx,by,bw,bh);
                        if(lr.intersects(brickRect)){
                            map.setBrickValue(0,i,j);
                            totalBricks--;
                            score+=10;
                            hit = true;
                            break A;
                        }
                    }
                }
            }
            if(!l.active || hit) it.remove();
        }

        repaint();
    }

    @Override
    public void keyPressed(KeyEvent e){
        int kc = e.getKeyCode();
        if(kc==KeyEvent.VK_LEFT) leftPressed=true;
        if(kc==KeyEvent.VK_RIGHT) rightPressed=true;
        if(kc==KeyEvent.VK_SPACE){
            for(Ball b: balls) if(b.attached){ b.attached=false; b.vx=(rand.nextDouble()*6-3); b.vy=-5-level*0.3; playing=true; }
        }
        if(kc==KeyEvent.VK_ENTER){
            if(lives<=0 || (totalBricks<=0 && level>=3 && advanceCounter<0)){
                level=1; lives=3; score=0; paddleWidth=110; initLevel(level);
            }
        }
        if(kc==KeyEvent.VK_L && laserReady){
            lasers.add(new Laser(paddleX + paddleWidth/2, 540));
            laserReady = false;
            Timer t = new Timer(400, ev->{ laserReady = true; });
            t.setRepeats(false);
            t.start();
        }
    }

    @Override
    public void keyReleased(KeyEvent e){ int kc=e.getKeyCode(); if(kc==KeyEvent.VK_LEFT) leftPressed=false; if(kc==KeyEvent.VK_RIGHT) rightPressed=false; }
    @Override
    public void keyTyped(KeyEvent e){}

    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            JFrame f=new JFrame("BlockBreaker");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            f.setResizable(false);
            f.add(new BlockBreaker());
            f.pack();
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }

    // ==== CLASSES ====
    static class Ball{
        double x,y,vx,vy; int radius; boolean attached=false;
        public Ball(double x,double y,int radius,double vx,double vy,boolean attached){ this.x=x; this.y=y; this.radius=radius; this.vx=vx; this.vy=vy; this.attached=attached; }
        public Rectangle getRect(){ return new Rectangle((int)(x-radius),(int)(y-radius),radius*2,radius*2);}
        public void draw(Graphics2D g){ g.setColor(Color.WHITE); g.fillOval((int)(x-radius),(int)(y-radius),radius*2,radius*2); g.setColor(Color.LIGHT_GRAY); g.drawOval((int)(x-radius),(int)(y-radius),radius*2,radius*2); }
    }

    static class PowerUp{
        enum Type{EXPAND,MULTI,BOMB,HEART}
        int x,y,size=20; double speed; Type type;
        public PowerUp(int x,int y,Type type){ this.x=x; this.y=y; this.type=type; speed=(type==Type.BOMB)?1.6:2.2; }
        public void draw(Graphics2D g){
            if(type==Type.EXPAND){ g.setColor(new Color(100,200,255)); g.fillRoundRect(x,y,size,size/3,4,4); g.setColor(Color.WHITE); g.drawRoundRect(x,y,size,size/3,4,4); g.setFont(new Font("Arial",Font.BOLD,10)); g.drawString("P",x+size/2-4,y+size/3+10);}
            else if(type==Type.MULTI){ g.setColor(new Color(180,255,180)); int cx=x+size/2,cy=y+size/2,len=8; g.setStroke(new BasicStroke(3)); g.drawLine(cx-len,cy,cx+len,cy); g.drawLine(cx,cy-len,cx,cy+len); g.setStroke(new BasicStroke(1)); }
            else if(type==Type.BOMB){ g.setColor(new Color(220,80,80)); g.fillOval(x,y,size,size); g.setColor(Color.BLACK); g.drawOval(x,y,size,size); g.setStroke(new BasicStroke(2)); g.drawLine(x+size/2,y-6,x+size/2,y); g.drawArc(x+size/2-4,y-12,8,12,0,180); g.setStroke(new BasicStroke(1)); }
            else if(type==Type.HEART){ g.setColor(Color.PINK); g.fillOval(x,y,size,size); g.setColor(Color.WHITE); g.drawOval(x,y,size,size); g.setFont(new Font("Arial",Font.BOLD,12)); g.drawString("♥",x+4,y+16);}
        }
    }

    static class MapGenerator{
        public int[][] map; public int brickWidth,brickHeight,totalBricks;
        public MapGenerator(int rows,int cols){ map=new int[rows][cols]; for(int i=0;i<rows;i++) for(int j=0;j<cols;j++) map[i][j]=1; totalBricks=rows*cols; brickWidth=540/cols; brickHeight=180/rows; }
        public void draw(Graphics2D g,Color c){ for(int i=0;i<map.length;i++) for(int j=0;j<map[0].length;j++) if(map[i][j]>0){ int x=j*brickWidth+80,y=i*brickHeight+40,w=brickWidth-4,h=map[i].length>0?brickHeight-6:brickHeight; g.setColor(c); g.fillRect(x,y,w,h); g.setColor(Color.DARK_GRAY); g.setStroke(new BasicStroke(2)); g.drawRect(x,y,w,h); } }
        public void setBrickValue(int v,int r,int c){ if(map[r][c]!=0 && v==0) totalBricks--; map[r][c]=v;}
    }

    static class Particle {
        double x, y, vx, vy;
        int life;
        Color color;

        public Particle(double x, double y, double vx, double vy, int life, Color color){
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
            this.life = life;
            this.color = color;
        }

        public void update(){ x += vx; y += vy; life--; }

        public void draw(Graphics2D g){ g.setColor(color); g.fillOval((int)x, (int)y, 4, 4); }

        public boolean isDead(){ return life <= 0; }
    }

    static class Laser {
        double x, y;
        double vy = -8;
        boolean active = true;

        public Laser(double x, double y){ this.x = x; this.y = y; }

        public void update(){ y += vy; if(y < 0) active = false; }

        public void draw(Graphics2D g){ g.setColor(Color.RED); g.fillRect((int)x-2, (int)y, 4, 15); }

        public Rectangle getRect(){ return new Rectangle((int)x-2, (int)y, 4, 15); }
    }
}
