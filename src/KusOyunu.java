import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;
import javax.microedition.lcdui.game.*;
import java.util.Random;

public class KusOyunu extends MIDlet {
    private Display display;
    private OyunEkrani canvas;

    public KusOyunu() {
        display = Display.getDisplay(this);
        canvas = new OyunEkrani();
    }

    public void startApp() {
        display.setCurrent(canvas);
        canvas.baslat();
    }

    public void pauseApp() {
    }

    public void destroyApp(boolean unconditional) {
        canvas.durdur();
    }
}

class OyunEkrani extends GameCanvas implements Runnable {
    private boolean calisiyor = false;
    private Thread oyunThread;
    private Random rand = new Random();

    // Ekran boyutlari (Nokia 6303: 240x320)
    private int genislik;
    private int yukseklik;

    // Kus degiskenleri
    private int kusX = 50;
    private int kusY = 150;
    private int kusBoyut = 16;
    private int hizY = 0;
    private final int yercekimi = 2;
    private final int ziplamaGucu = -12;

    // Boru degiskenleri
    private int boruX = 240;
    private int boruGenislik = 35;
    private int boruBosluk = 85;
    private int ustBoruYukseklik = 100;
    private final int boruHizi = 4;

    // Oyun durumu
    private int skor = 0;
    private boolean oyunBitti = false;

    public OyunEkrani() {
        super(true);
        setFullScreenMode(true);
    }

    public void baslat() {
        genislik = getWidth();
        yukseklik = getHeight();
        calisiyor = true;
        oyunThread = new Thread(this);
        oyunThread.start();
    }

    public void durdur() {
        calisiyor = false;
    }

    public void run() {
        Graphics g = getGraphics();
        while (calisiyor) {
            girdiKontrol();
            if (!oyunBitti) {
                guncelle();
            }
            ciz(g);
            flushGraphics();

            try {
                Thread.sleep(40);
            } catch (InterruptedException e) {
            }
        }
    }

    private void girdiKontrol() {
        int tuslar = getKeyStates();
        if ((tuslar & FIRE_PRESSED) != 0) {
            if (oyunBitti) {
                yenidenBaslat();
            } else {
                hizY = ziplamaGucu;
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
            ustBoruYukseklik = 30 + rand.nextInt(maxUst);
            skor++;
        }

        if (kusY < 0 || kusY + kusBoyut > yukseklik) {
            oyunBitti = true;
        }

        if (kusX + kusBoyut > boruX && kusX < boruX + boruGenislik) {
            if (kusY < ustBoruYukseklik || kusY + kusBoyut > ustBoruYukseklik + boruBosluk) {
                oyunBitti = true;
            }
        }
    }

    private void ciz(Graphics g) {
        // Gokyuzu
        g.setColor(135, 206, 235);
        g.fillRect(0, 0, genislik, yukseklik);

        // Borular
        g.setColor(34, 139, 34);
        g.fillRect(boruX, 0, boruGenislik, ustBoruYukseklik);
        int altBoruY = ustBoruYukseklik + boruBosluk;
        g.fillRect(boruX, altBoruY, boruGenislik, yukseklik - altBoruY);

        // Kus
        g.setColor(255, 215, 0);
        g.fillRect(kusX, kusY, kusBoyut, kusBoyut);
        g.setColor(255, 69, 0);
        g.fillRect(kusX + kusBoyut, kusY + 5, 5, 5);

        // Skor
        g.setColor(0, 0, 0);
        g.drawString("Skor: " + skor, 10, 10, Graphics.TOP | Graphics.LEFT);

        // Oyun bitti ekrani
        if (oyunBitti) {
            g.setColor(200, 0, 0);
            g.drawString("OYUN BITTI!", genislik / 2, yukseklik / 2 - 15, Graphics.HCENTER | Graphics.TOP);
            g.setColor(0, 0, 0);
            g.drawString("Tekrar icin 5'e bas", genislik / 2, yukseklik / 2 + 10, Graphics.HCENTER | Graphics.TOP);
        }
    }

    private void yenidenBaslat() {
        kusY = 150;
        hizY = 0;
        boruX = genislik;
        skor = 0;
        oyunBitti = false;
    }
}
