import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import java.util.Random;

public class KusOyunu extends MIDlet {
    private Display display;
    private OyunEkrani ekran;

    public KusOyunu() {
        display = Display.getDisplay(this);
        ekran = new OyunEkrani(this);
    }

    public void startApp() {
        display.setCurrent(ekran);
        ekran.baslat();
    }

    public void pauseApp() {
        ekran.duraklat();
    }

    public void destroyApp(boolean unconditional) {
        ekran.durdur();
    }
}

class OyunEkrani extends Canvas implements Runnable {
    private KusOyunu midlet;
    private Thread thread;
    private boolean calisiyor = false;
    private boolean oyunBitti = false;
    private Random rand = new Random();

    private int genislik = 240;
    private int yukseklik = 320;

    private int kusX = 50;
    private int kusY = 140;
    private int kusBoyut = 16;
    private int hizY = 0;
    private final int yercekimi = 2;
    private final int ziplama = -11;

    private int boruX = 240;
    private int boruGenislik = 36;
    private int boruBosluk = 88;
    private int ustBoru = 90;
    private final int boruHizi = 4;

    private int skor = 0;

    public OyunEkrani(KusOyunu midlet) {
        this.midlet = midlet;
        setFullScreenMode(true);
    }

    public void baslat() {
        int w = getWidth();
        int h = getHeight();
        if (w > 0) {
            genislik = w;
        }
        if (h > 0) {
            yukseklik = h;
        }
        if (!calisiyor) {
            calisiyor = true;
            thread = new Thread(this);
            thread.start();
        }
    }

    public void duraklat() {
        calisiyor = false;
    }

    public void durdur() {
        calisiyor = false;
    }

    public void run() {
        while (calisiyor) {
            if (!oyunBitti) {
                guncelle();
            }
            repaint();
            serviceRepaints();
            try {
                Thread.sleep(40);
            } catch (InterruptedException e) {
            }
        }
    }

    private void guncelle() {
        hizY += yercekimi;
        kusY += hizY;

        boruX -= boruHizi;
        if (boruX + boruGenislik < 0) {
            boruX = genislik;
            int maxUst = yukseklik - boruBosluk - 60;
            if (maxUst < 20) {
                maxUst = 20;
            }
            ustBoru = 30 + rand.nextInt(maxUst);
            skor++;
        }

        if (kusY < 0 || kusY + kusBoyut > yukseklik) {
            oyunBitti = true;
        }

        if (kusX + kusBoyut > boruX && kusX < boruX + boruGenislik) {
            int altBoru = ustBoru + boruBosluk;
            if (kusY < ustBoru || kusY + kusBoyut > altBoru) {
                oyunBitti = true;
            }
        }
    }

    protected void keyPressed(int keyCode) {
        int gameAction = getGameAction(keyCode);
        if (gameAction == FIRE || keyCode == KEY_NUM5) {
            if (oyunBitti) {
                yenidenBaslat();
            } else {
                hizY = ziplama;
            }
        }
    }

    private void yenidenBaslat() {
        kusY = yukseklik / 2 - 20;
        hizY = 0;
        boruX = genislik;
        skor = 0;
        oyunBitti = false;
    }

    protected void paint(Graphics g) {
        g.setColor(135, 206, 235);
        g.fillRect(0, 0, genislik, yukseklik);

        g.setColor(34, 139, 34);
        g.fillRect(boruX, 0, boruGenislik, ustBoru);
        int altBoru = ustBoru + boruBosluk;
        g.fillRect(boruX, altBoru, boruGenislik, yukseklik - altBoru);

        g.setColor(255, 215, 0);
        g.fillRect(kusX, kusY, kusBoyut, kusBoyut);
        g.setColor(255, 69, 0);
        g.fillRect(kusX + kusBoyut, kusY + 5, 5, 5);

        g.setColor(0, 0, 0);
        g.drawString("Skor: " + skor, 10, 10, Graphics.TOP | Graphics.LEFT);

        if (oyunBitti) {
            g.setColor(200, 0, 0);
            g.drawString("OYUN BITTI!", genislik / 2, yukseklik / 2 - 15, Graphics.HCENTER | Graphics.TOP);
            g.setColor(0, 0, 0);
            g.drawString("5 veya Orta Tus", genislik / 2, yukseklik / 2 + 8, Graphics.HCENTER | Graphics.TOP);
        }
    }
}
