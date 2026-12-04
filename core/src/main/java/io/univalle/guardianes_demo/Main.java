package io.univalle.guardianes_demo;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.AudioDevice;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;

public class Main extends ApplicationAdapter {
    // =====================================================
    // ESTADOS GLOBALES DEL JUEGO (FLUJO COMPLETO)
    // =====================================================
    private enum EstadoJuego {
        MENU,
        FASE_AVENTURA,
        MINIJUEGO_ROMPECABEZAS,
        MINIJUEGO_MEMORIA,
        FASE_FINAL_CASTILLO,
        GAME_OVER,
        VICTORIA
    }

    private EstadoJuego estadoActual = EstadoJuego.MENU;

    // =====================================================
    // TAMAÑO DE PANTALLA Y MUNDO EXTENDIDO
    // =====================================================
    private static final int ANCHO_PANTALLA = 1820;
    private static final int ALTO_PANTALLA = 1040;
    private static final float LARGO_MUNDO = 4800f;

    // =====================================================
    // OBJETOS DE DIBUJO
    // =====================================================
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private OrthographicCamera camera;
    private OrthographicCamera hudCamera;
    private FitViewport viewport;
    private BitmapFont fontTitulo, fontHUD, fontMision;
    private GlyphLayout glyphLayout = new GlyphLayout();

    // =====================================================
    // RECURSOS GRÁFICOS
    // =====================================================
    private Texture fondo;
    private Texture texturaNube;
    private Texture texturaEstrellaPoder;

    private Texture texPonyCaged;
    private Texture texPonyFree;
    private Texture texShadowBoss;
    private Texture texMagicKey;

    private Texture[] personajeWalk = new Texture[4];
    private Texture[] personajeJump = new Texture[3];
    private Texture[] personajeCrouch = new Texture[2];
    private Texture personajeActual;

    // Botones táctiles
    private Texture btnIzquierdaActivo, btnIzquierdaInactivo;
    private Texture btnDerechaActivo, btnDerechaInactivo;
    private Texture btnArribaActivo, btnArribaInactivo;
    private Texture btnAbajoActivo, btnAbajoInactivo;
    private Texture btnPoderActivo, btnPoderInactivo;

    private Rectangle rectBtnIzquierda;
    private Rectangle rectBtnDerecha;
    private Rectangle rectBtnArriba;
    private Rectangle rectBtnAbajo;
    private Rectangle rectBtnPoder;

    private Rectangle rectBtnJugarMenu = new Rectangle(ANCHO_PANTALLA / 2f - 230f, 110f, 460f, 115f);
    private Rectangle rectBtnSalirHUD = new Rectangle(ANCHO_PANTALLA - 205f, ALTO_PANTALLA - 102f, 155f, 64f);
    private Rectangle rectBtnSonidoHUD = new Rectangle(ANCHO_PANTALLA - 380f, ALTO_PANTALLA - 102f, 160f, 64f);
    private Rectangle rectBtnReintentar = new Rectangle(ANCHO_PANTALLA / 2f - 260f, 220f, 520f, 115f);

    private boolean botonIzquierdaActivo = false;
    private boolean botonDerechaActivo = false;
    private boolean botonArribaActivo = false;
    private boolean botonAbajoActivo = false;
    private boolean botonPoderActivo = false;

    private boolean arribaPresionadoAnterior = false;
    private Vector3 tempCoords = new Vector3();

    // =====================================================
    // PERSONALIZACIÓN DEL UNICORNIO (MENÚ)
    // =====================================================
    private final Color[] coloresUnicornio = {
        Color.WHITE,
        Color.valueOf("#FFB3D9"),
        Color.valueOf("#99E6FF"),
        Color.valueOf("#FFE680"),
        Color.valueOf("#D9B3FF")
    };
    private final String[] nombresColores = {"CLASICO", "ROSA HADA", "CELESTE", "DORADO", "LAVANDA"};
    private int colorSeleccionadoIdx = 0;
    private boolean tieneCorona = true;
    private Rectangle rectBtnColor = new Rectangle(ANCHO_PANTALLA / 2f - 450f, 255f, 420f, 75f);
    private Rectangle rectBtnCorona = new Rectangle(ANCHO_PANTALLA / 2f + 30f, 255f, 420f, 75f);

    // =====================================================
    // AUDIO SINTETIZADO
    // =====================================================
    private volatile boolean musicaActiva = true;
    private volatile boolean juegoCerrado = false;
    private Thread hiloMusicaFondo;
    private float cooldownAudioBtn = 0f;

    // =====================================================
    // PERSONAJE PRINCIPAL Y PONI COMPAÑERO
    // =====================================================
    private static final float SUELO_BASE_Y = 145f;
    private float posXPersonaje = 180f;
    private float posYPersonaje = SUELO_BASE_Y;
    private float camaraX = 0f;

    private float ancho = 190f;
    private float altoNormal = 175f;
    private float altoCrouch = 125f;
    private float velocidadMovimiento = 460f;

    private static final float GRAVEDAD = -1650f;
    private static final float VELOCIDAD_SALTO = 870f;
    private static final int MAX_SALTOS = 2;

    private boolean estaSaltando = false;
    private int saltosRealizados = 0;
    private float velocidadY = 0f;
    private boolean estaAgachado = false;

    private boolean seEstaMoviendo = false;
    private boolean mirandoDerecha = true;
    private int frameActual = 0;
    private float tiempoAnimacion = 0f;
    private float tiempoEntreFrames = 0.12f;
    private int jumpFrameIndex = 0;

    private boolean tienePoniAliado = false;
    private float ponyAmigoX = 110f;
    private float ponyAmigoY = SUELO_BASE_Y;
    private boolean ponyMiraDerecha = true;

    // =====================================================
    // FASE 1: AVENTURA DEL BOSQUE
    // =====================================================
    private int pasoFase1 = 1; // 1=4 Llaves | 2=Guardián | 3=Liberar Poni | 4=Portal Minijuegos
    private boolean[] gemasRecolectadas = new boolean[4];
    private Rectangle[] rectGemasMundo = new Rectangle[4];

    private Rectangle rectBoss = new Rectangle(3150f, 340f, 240f, 220f);
    private int vidaBoss = 5;
    private int vidaBossMax = 5;
    private float timerAtaqueBoss = 0f;
    private float flashGolpeBoss = 0f;

    private Rectangle rectJaulaPoni = new Rectangle(3950f, SUELO_BASE_Y, 185f, 175f);
    private Rectangle rectPortalMinijuegos = new Rectangle(4380f, SUELO_BASE_Y, 190f, 250f);

    // =====================================================
    // FASE 2: ROMPECABEZAS DESLIZANTE REAL 3x3 (8-PUZZLE)
    // =====================================================
    private Texture imagenPuzzleCompleta;
    private TextureRegion[] regionesPuzzle = new TextureRegion[9];
    private int[] tableroPuzzle = new int[9];
    private Rectangle[] celdasPuzzleRect = new Rectangle[9];
    private Rectangle rectBtnResolverDemo = new Rectangle(ANCHO_PANTALLA - 370f, 95f, 310f, 80f);
    private Rectangle rectBtnMezclarPuzzle = new Rectangle(60f, 95f, 310f, 80f);
    private int movimientosPuzzle = 0;
    private float cooldownToquePuzzle = 0f;

    // =====================================================
    // FASE 3: MEMORIA DE DOBLES CARTAS (8 CARTAS / 4 PAREJAS)
    // =====================================================
    private Rectangle[] cartasRect = new Rectangle[8];
    private int[] cartasTipo = new int[8]; // 0=Unicornio, 1=Poni, 2=Llave, 3=Estrella
    private boolean[] cartaEmparejada = new boolean[8];
    private float[] cartaAnimFlip = new float[8];
    private int cartaVolteada1 = -1;
    private int cartaVolteada2 = -1;
    private float timerOcultarCartas = 0f;

    // =====================================================
    // FASE 4: CIERRE EN EL REINO DEL ARCOÍRIS
    // =====================================================
    private Rectangle rectPortalCastillo = new Rectangle(1520f, SUELO_BASE_Y, 210f, 270f);
    private Array<Rectangle> estrellasFinales = new Array<>();

    // =====================================================
    // PLATAFORMAS, PROYECTILES Y PARTÍCULAS
    // =====================================================
    private static class PlataformaNube {
        Rectangle bounds;
        float baseX, rangoX, velocidad, deltaXActual;

        PlataformaNube(float x, float y, float w, float h, float rangoX, float velocidad) {
            this.bounds = new Rectangle(x, y, w, h);
            this.baseX = x;
            this.rangoX = rangoX;
            this.velocidad = velocidad;
            this.deltaXActual = 0f;
        }
    }

    private static class Proyectil {
        Rectangle bounds;
        float vx, vy;
        boolean esDelJugador;
        boolean esDelAliado;

        Proyectil(float x, float y, float w, float h, float vx, float vy, boolean esDelJugador, boolean esDelAliado) {
            this.bounds = new Rectangle(x, y, w, h);
            this.vx = vx;
            this.vy = vy;
            this.esDelJugador = esDelJugador;
            this.esDelAliado = esDelAliado;
        }
    }

    private static class DestelloArcoiris {
        float x, y, vx, vy, vida, radio;
        Color color;

        DestelloArcoiris(float x, float y, float vx, float vy, float radio, Color color) {
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.radio = radio;
            this.vida = 0.55f;
            this.color = color;
        }
    }

    private Array<PlataformaNube> plataformas = new Array<>();
    private Array<Proyectil> proyectiles = new Array<>();
    private Array<DestelloArcoiris> destellos = new Array<>();

    private float cooldownPoder = 0f;
    private float timerEstela = 0f;
    private float tiempoInvulnerable = 0f;
    private float tiempoGlobal = 0f;
    private int vidas = 4;
    private int vidasMax = 4;
    private int estrellasPuntos = 0;

    // =====================================================
    // CREATE
    // =====================================================
    @Override
    public void create() {
        juegoCerrado = false;
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();

        camera = new OrthographicCamera();
        viewport = new FitViewport(ANCHO_PANTALLA, ALTO_PANTALLA, camera);
        viewport.apply();
        camera.position.set(ANCHO_PANTALLA / 2f, ALTO_PANTALLA / 2f, 0);
        camera.update();

        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, ANCHO_PANTALLA, ALTO_PANTALLA);
        hudCamera.update();

        fontTitulo = new BitmapFont();
        fontTitulo.getData().setScale(4.6f);

        fontHUD = new BitmapFont();
        fontHUD.getData().setScale(2.3f);

        fontMision = new BitmapFont();
        fontMision.getData().setScale(2.05f);

        fondo = cargarTexturaSimple("backgroud_uni.jpg", "backgroud_uni.jpeg");
        texturaNube = cargarSpriteSinFondo("cloud_plat.png");
        texturaEstrellaPoder = cargarSpriteSinFondo("star_boost.png");

        texPonyCaged = cargarSpriteSinFondo("pony_caged.png");
        texPonyFree = cargarSpriteSinFondo("pony_free.png");
        texShadowBoss = cargarSpriteSinFondo("shadow_boss.png");
        texMagicKey = cargarSpriteSinFondo("magic_key.png");

        personajeWalk[0] = cargarSpriteSinFondo("characters/player/guardian/walk/walk_1.png");
        personajeWalk[1] = cargarSpriteSinFondo(
            "characters/player/guardian/walk/walk_2.png",
            "characters/player/guardian/walk/walk_2..png"
        );
        personajeWalk[2] = cargarSpriteSinFondo("characters/player/guardian/walk/walk_3.png");
        personajeWalk[3] = cargarSpriteSinFondo("characters/player/guardian/walk/walk_4.png");

        personajeJump[0] = cargarSpriteSinFondo("characters/player/guardian/jump/jump_1.png");
        personajeJump[1] = cargarSpriteSinFondo("characters/player/guardian/jump/jump_2.png");
        personajeJump[2] = cargarSpriteSinFondo("characters/player/guardian/jump/jump_3.png");
        for (int i = 0; i < 3; i++) {
            if (personajeJump[i] == null) personajeJump[i] = personajeWalk[0];
        }

        Texture texCrouch = cargarSpriteSinFondo("characters/player/guardian/crouch/crouch_1.png");
        if (texCrouch == null) texCrouch = personajeWalk[0];
        personajeCrouch[0] = texCrouch;
        personajeCrouch[1] = texCrouch;

        personajeActual = personajeWalk[0];

        btnIzquierdaActivo = cargarTexturaSimple("buttons/izq_ac.png");
        btnIzquierdaInactivo = cargarTexturaSimple("buttons/izq_ina.png");
        btnDerechaActivo = cargarTexturaSimple("buttons/dere_ac.png");
        btnDerechaInactivo = cargarTexturaSimple("buttons/dere_ina.png");
        btnArribaActivo = cargarTexturaSimple("buttons/arriba_ac.png");
        btnArribaInactivo = cargarTexturaSimple("buttons/arriba_ina.png");
        btnAbajoActivo = cargarTexturaSimple("buttons/abajo_ac.png");
        btnAbajoInactivo = cargarTexturaSimple("buttons/abaja_ina.png", "buttons/abajo_ina.png");
        btnPoderActivo = cargarTexturaSimple("buttons/power_ac.png");
        btnPoderInactivo = cargarTexturaSimple("buttons/power_ina.png");

        rectBtnIzquierda = new Rectangle(70, 60, 155, 155);
        rectBtnDerecha = new Rectangle(255, 60, 155, 155);
        rectBtnPoder = new Rectangle(1210, 60, 155, 155);
        rectBtnAbajo = new Rectangle(1395, 60, 155, 155);
        rectBtnArriba = new Rectangle(1580, 190, 165, 165);

        construirImagenPuzzleReal();
        iniciarMusicaFondo();
        configurarFaseAventura();
        estadoActual = EstadoJuego.MENU;
    }

    private void construirImagenPuzzleReal() {
        int size = 600;
        Pixmap lienzo = new Pixmap(size, size, Pixmap.Format.RGBA8888);

        for (int y = 0; y < size; y++) {
            float t = (float) y / size;
            lienzo.setColor(0.22f + 0.35f * t, 0.14f + 0.25f * t, 0.58f + 0.32f * (1f - t), 1f);
            lienzo.drawLine(0, y, size, y);
        }

        if (fondo != null) {
            if (!fondo.getTextureData().isPrepared()) fondo.getTextureData().prepare();
            Pixmap pxFondo = fondo.getTextureData().consumePixmap();
            lienzo.drawPixmap(pxFondo, 0, 0, pxFondo.getWidth(), pxFondo.getHeight(), 0, 0, size, size);
            pxFondo.dispose();
        }

        lienzo.setColor(Color.GOLD);
        for (int b = 0; b < 10; b++) {
            lienzo.drawRectangle(b, b, size - b * 2, size - b * 2);
        }

        estamparEnPixmap(lienzo, "characters/player/guardian/walk/walk_1.png", 65, 220, 240, 230);
        estamparEnPixmap(lienzo, "pony_free.png", 315, 235, 220, 210);
        estamparEnPixmap(lienzo, "magic_key.png", 255, 75, 95, 95);

        imagenPuzzleCompleta = new Texture(lienzo);
        lienzo.dispose();

        int tileW = size / 3;
        int tileH = size / 3;
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                int idx = fila * 3 + col;
                regionesPuzzle[idx] = new TextureRegion(
                    imagenPuzzleCompleta,
                    col * tileW,
                    fila * tileH,
                    tileW,
                    tileH
                );
            }
        }
    }

    private void estamparEnPixmap(Pixmap destino, String ruta, int dx, int dy, int dw, int dh) {
        try {
            if (!Gdx.files.internal(ruta).exists()) return;
            Pixmap src = new Pixmap(Gdx.files.internal(ruta));
            int corner = src.getPixel(0, 0);
            float bgR = ((corner >>> 24) & 0xff) / 255f;
            float bgG = ((corner >>> 16) & 0xff) / 255f;
            float bgB = ((corner >>> 8) & 0xff) / 255f;
            float bgA = (corner & 0xff) / 255f;
            boolean solido = bgA > 0.9f;

            Pixmap limpio = new Pixmap(src.getWidth(), src.getHeight(), Pixmap.Format.RGBA8888);
            for (int y = 0; y < src.getHeight(); y++) {
                for (int x = 0; x < src.getWidth(); x++) {
                    int p = src.getPixel(x, y);
                    float r = ((p >>> 24) & 0xff) / 255f;
                    float g = ((p >>> 16) & 0xff) / 255f;
                    float b = ((p >>> 8) & 0xff) / 255f;
                    float a = (p & 0xff) / 255f;
                    if (solido) {
                        float dist = Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                        boolean verde = (g > 0.45f && g > r * 1.25f && g > b * 1.25f);
                        if (dist < 0.28f || verde) a = 0f;
                    }
                    limpio.setColor(r, g, b, a);
                    limpio.drawPixel(x, y);
                }
            }
            destino.drawPixmap(limpio, 0, 0, limpio.getWidth(), limpio.getHeight(), dx, dy, dw, dh);
            src.dispose();
            limpio.dispose();
        } catch (Exception ignored) {}
    }

    // =====================================================
    // CONFIGURACIÓN DE FASES Y MINIJUEGOS
    // =====================================================
    private void configurarFaseAventura() {
        estadoActual = EstadoJuego.FASE_AVENTURA;
        vidas = vidasMax;
        estrellasPuntos = 0;
        tienePoniAliado = false;
        pasoFase1 = 1;

        posXPersonaje = 180f;
        posYPersonaje = SUELO_BASE_Y;
        velocidadY = 0f;
        estaSaltando = false;
        saltosRealizados = 0;
        camaraX = 0f;

        vidaBossMax = 5;
        vidaBoss = vidaBossMax;
        rectBoss.set(3150f, 340f, 240f, 220f);
        rectJaulaPoni.set(3950f, SUELO_BASE_Y, 185f, 175f);

        for (int i = 0; i < 4; i++) gemasRecolectadas[i] = false;

        proyectiles.clear();
        destellos.clear();
        plataformas.clear();

        plataformas.add(new PlataformaNube(500, 290, 240, 65, 0f, 0f));
        plataformas.add(new PlataformaNube(870, 445, 240, 65, 0f, 0f));
        plataformas.add(new PlataformaNube(1280, 320, 240, 65, 95f, 1.6f));
        plataformas.add(new PlataformaNube(1720, 470, 240, 65, 0f, 0f));
        plataformas.add(new PlataformaNube(2150, 340, 240, 65, 110f, 1.8f));
        plataformas.add(new PlataformaNube(2640, 310, 240, 65, 0f, 0f));
        plataformas.add(new PlataformaNube(3550, 310, 240, 65, 0f, 0f));

        rectGemasMundo[0] = new Rectangle(585, 385, 75, 75);
        rectGemasMundo[1] = new Rectangle(955, 540, 75, 75);
        rectGemasMundo[2] = new Rectangle(1800, 565, 75, 75);
        rectGemasMundo[3] = new Rectangle(2230, 435, 75, 75);
    }

    private void iniciarRompecabezasDeslizanteReal() {
        estadoActual = EstadoJuego.MINIJUEGO_ROMPECABEZAS;
        movimientosPuzzle = 0;
        cooldownToquePuzzle = 0.25f;

        for (int i = 0; i < 9; i++) tableroPuzzle[i] = i;

        int hueco = 8;
        int anteriorHueco = -1;
        for (int paso = 0; paso < 35; paso++) {
            int fila = hueco / 3;
            int col = hueco % 3;
            Array<Integer> vecinos = new Array<>();
            if (fila > 0) vecinos.add((fila - 1) * 3 + col);
            if (fila < 2) vecinos.add((fila + 1) * 3 + col);
            if (col > 0) vecinos.add(fila * 3 + (col - 1));
            if (col < 2) vecinos.add(fila * 3 + (col + 1));

            vecinos.removeValue(anteriorHueco, true);
            int elegido = vecinos.random();
            tableroPuzzle[hueco] = tableroPuzzle[elegido];
            tableroPuzzle[elegido] = 8;
            anteriorHueco = hueco;
            hueco = elegido;
        }

        float tamCelda = 215f;
        float inicioX = 430f;
        float inicioY = 640f;
        for (int fila = 0; fila < 3; fila++) {
            for (int col = 0; col < 3; col++) {
                int idx = fila * 3 + col;
                celdasPuzzleRect[idx] = new Rectangle(
                    inicioX + col * (tamCelda + 8f),
                    inicioY - fila * (tamCelda + 8f),
                    tamCelda,
                    tamCelda
                );
            }
        }
        reproducirSfx(4);
    }

    private void iniciarMinijuegoMemoria() {
        estadoActual = EstadoJuego.MINIJUEGO_MEMORIA;
        cartaVolteada1 = -1;
        cartaVolteada2 = -1;
        timerOcultarCartas = 0f;

        Array<Integer> baraja = new Array<>();
        for (int t = 0; t < 4; t++) {
            baraja.add(t);
            baraja.add(t);
        }
        baraja.shuffle();

        float anchoCarta = 240f;
        float altoCarta = 290f;
        float sepX = 45f;
        float sepY = 40f;
        float inicioX = (ANCHO_PANTALLA - (4 * anchoCarta + 3 * sepX)) / 2f;
        float filaSuperiorY = 510f;
        float filaInferiorY = filaSuperiorY - altoCarta - sepY;

        for (int i = 0; i < 8; i++) {
            cartasTipo[i] = baraja.get(i);
            cartaEmparejada[i] = false;
            cartaAnimFlip[i] = 0f;
            int col = i % 4;
            float y = (i < 4) ? filaSuperiorY : filaInferiorY;
            cartasRect[i] = new Rectangle(inicioX + col * (anchoCarta + sepX), y, anchoCarta, altoCarta);
        }
        reproducirSfx(4);
    }

    private void iniciarFaseFinalCastillo() {
        estadoActual = EstadoJuego.FASE_FINAL_CASTILLO;
        posXPersonaje = 160f;
        posYPersonaje = SUELO_BASE_Y;
        velocidadY = 0f;
        estaSaltando = false;
        saltosRealizados = 0;
        tienePoniAliado = true;
        ponyAmigoX = 80f;
        ponyAmigoY = SUELO_BASE_Y;

        estrellasFinales.clear();
        for (int i = 0; i < 8; i++) {
            estrellasFinales.add(new Rectangle(360f + i * 135f, 240f + (i % 3) * 110f, 70f, 70f));
        }
        reproducirSfx(6);
    }

    private void unprojectHUD(int pointer, Vector3 out) {
        out.set(Gdx.input.getX(pointer), Gdx.input.getY(pointer), 0);
        viewport.setCamera(hudCamera);
        viewport.unproject(out);
        viewport.setCamera(camera);
    }

    private Texture cargarTexturaSimple(String... rutas) {
        for (String ruta : rutas) {
            try {
                if (Gdx.files.internal(ruta).exists()) {
                    return new Texture(Gdx.files.internal(ruta));
                }
            } catch (Exception ignored) {}
        }
        return null;
    }

    private Texture cargarSpriteSinFondo(String... rutas) {
        for (String ruta : rutas) {
            try {
                if (!Gdx.files.internal(ruta).exists()) continue;

                Pixmap original = new Pixmap(Gdx.files.internal(ruta));
                Pixmap limpio = new Pixmap(original.getWidth(), original.getHeight(), Pixmap.Format.RGBA8888);

                int cornerPixel = original.getPixel(0, 0);
                float bgR = ((cornerPixel >>> 24) & 0xff) / 255f;
                float bgG = ((cornerPixel >>> 16) & 0xff) / 255f;
                float bgB = ((cornerPixel >>> 8) & 0xff) / 255f;
                float bgA = (cornerPixel & 0xff) / 255f;
                boolean tieneFondoSolido = bgA > 0.9f;

                for (int y = 0; y < original.getHeight(); y++) {
                    for (int x = 0; x < original.getWidth(); x++) {
                        int p = original.getPixel(x, y);
                        float r = ((p >>> 24) & 0xff) / 255f;
                        float g = ((p >>> 16) & 0xff) / 255f;
                        float b = ((p >>> 8) & 0xff) / 255f;
                        float a = (p & 0xff) / 255f;

                        if (tieneFondoSolido) {
                            float dist = Math.abs(r - bgR) + Math.abs(g - bgG) + Math.abs(b - bgB);
                            boolean esVerdeChroma = (g > 0.45f && g > r * 1.25f && g > b * 1.25f);
                            if (dist < 0.28f || esVerdeChroma) {
                                a = 0f;
                            }
                        }
                        limpio.setColor(r, g, b, a);
                        limpio.drawPixel(x, y);
                    }
                }

                Texture tex = new Texture(limpio);
                original.dispose();
                limpio.dispose();
                return tex;
            } catch (Exception ignored) {}
        }
        return null;
    }

    private void crearDestellosArcoiris(float x, float y, int cantidad, float velocidadMax) {
        Color[] paleta = {
            Color.valueOf("#FF5252"),
            Color.valueOf("#FFD740"),
            Color.valueOf("#69F0AE"),
            Color.valueOf("#40C4FF"),
            Color.valueOf("#E040FB")
        };
        for (int i = 0; i < cantidad; i++) {
            Color c = paleta[MathUtils.random(paleta.length - 1)];
            destellos.add(new DestelloArcoiris(
                x, y,
                MathUtils.random(-velocidadMax, velocidadMax),
                MathUtils.random(-velocidadMax * 0.6f, velocidadMax),
                MathUtils.random(6f, 13f),
                c
            ));
        }
    }

    private void vibrarCorto(int ms) {
        try {
            Gdx.input.vibrate(ms);
        } catch (Exception ignored) {}
    }

    // =====================================================
    // SISTEMA DE AUDIO SINTETIZADO
    // =====================================================
    private void iniciarMusicaFondo() {
        hiloMusicaFondo = new Thread(() -> {
            AudioDevice device = null;
            try {
                int sampleRate = 22050;
                device = Gdx.audio.newAudioDevice(sampleRate, true);

                float[] melodia = {
                    523.25f, 659.25f, 783.99f, 1046.50f,
                    880.00f, 783.99f, 659.25f, 587.33f,
                    523.25f, 659.25f, 783.99f, 659.25f,
                    587.33f, 698.46f, 659.25f, 523.25f
                };
                float[] bajos = {
                    130.81f, 130.81f, 196.00f, 196.00f,
                    174.61f, 174.61f, 130.81f, 146.83f,
                    130.81f, 130.81f, 196.00f, 196.00f,
                    146.83f, 174.61f, 196.00f, 130.81f
                };
                float duracionNota = 0.25f;
                int samplesPorNota = (int) (sampleRate * duracionNota);
                short[] buffer = new short[samplesPorNota];
                int idx = 0;

                while (!juegoCerrado) {
                    if (!musicaActiva || estadoActual == EstadoJuego.GAME_OVER || estadoActual == EstadoJuego.VICTORIA) {
                        Thread.sleep(120);
                        continue;
                    }

                    float fMel = melodia[idx % melodia.length];
                    float fBaj = bajos[idx % bajos.length];

                    for (int i = 0; i < samplesPorNota; i++) {
                        float t = (float) i / sampleRate;
                        float progreso = (float) i / samplesPorNota;
                        float envMel = (progreso < 0.08f) ? (progreso / 0.08f) : (1.0f - progreso * 0.65f);
                        float envBaj = 1.0f - progreso * 0.4f;

                        double ondaMel = Math.sin(2.0 * Math.PI * fMel * t) * 0.60
                            + Math.sin(4.0 * Math.PI * fMel * t) * 0.22;
                        double ondaBaj = Math.sin(2.0 * Math.PI * fBaj * t) * 0.50;

                        double mezcla = (ondaMel * envMel * 3600.0) + (ondaBaj * envBaj * 2400.0);
                        buffer[i] = (short) MathUtils.clamp((float) mezcla, -32000f, 32000f);
                    }

                    device.writeSamples(buffer, 0, samplesPorNota);
                    idx++;
                }
            } catch (Exception ignored) {
            } finally {
                if (device != null) {
                    try { device.dispose(); } catch (Exception ignored) {}
                }
            }
        });
        hiloMusicaFondo.setDaemon(true);
        hiloMusicaFondo.start();
    }

    private void reproducirSfx(final int tipo) {
        if (!musicaActiva) return;
        new Thread(() -> {
            AudioDevice device = null;
            try {
                int sampleRate = 22050;
                device = Gdx.audio.newAudioDevice(sampleRate, true);

                if (tipo == 1) {
                    int samples = (int) (sampleRate * 0.13f);
                    short[] buf = new short[samples];
                    for (int i = 0; i < samples; i++) {
                        float p = (float) i / samples;
                        float freq = 320f + 420f * p;
                        buf[i] = (short) (Math.sin(2.0 * Math.PI * freq * ((float) i / sampleRate)) * 9500 * (1f - p * 0.7f));
                    }
                    device.writeSamples(buf, 0, samples);
                } else if (tipo == 2) {
                    int samples = (int) (sampleRate * 0.08f);
                    short[] buf = new short[samples];
                    for (int i = 0; i < samples; i++) {
                        float p = (float) i / samples;
                        float freq = 1050f - 550f * p;
                        buf[i] = (short) (Math.sin(2.0 * Math.PI * freq * ((float) i / sampleRate)) * 8000 * (1f - p));
                    }
                    device.writeSamples(buf, 0, samples);
                } else if (tipo == 3) {
                    float[] notas = {440f, 659.25f, 880f};
                    for (float f : notas) {
                        int samples = (int) (sampleRate * 0.055f);
                        short[] buf = new short[samples];
                        for (int i = 0; i < samples; i++) {
                            float env = 1f - ((float) i / samples);
                            buf[i] = (short) (Math.sin(2.0 * Math.PI * f * ((float) i / sampleRate)) * 10500 * env);
                        }
                        device.writeSamples(buf, 0, samples);
                    }
                } else if (tipo == 4) {
                    float[] notas = {659.25f, 880f, 1174.66f};
                    for (float f : notas) {
                        int samples = (int) (sampleRate * 0.06f);
                        short[] buf = new short[samples];
                        for (int i = 0; i < samples; i++) {
                            float env = 1f - ((float) i / samples) * 0.5f;
                            buf[i] = (short) (Math.sin(2.0 * Math.PI * f * ((float) i / sampleRate)) * 9500 * env);
                        }
                        device.writeSamples(buf, 0, samples);
                    }
                } else if (tipo == 5) {
                    int samples = (int) (sampleRate * 0.22f);
                    short[] buf = new short[samples];
                    for (int i = 0; i < samples; i++) {
                        float p = (float) i / samples;
                        float freq = 230f - 115f * p;
                        buf[i] = (short) (Math.sin(2.0 * Math.PI * freq * ((float) i / sampleRate)) * 11000 * (1f - p));
                    }
                    device.writeSamples(buf, 0, samples);
                } else if (tipo == 6) {
                    float[] notas = {523.25f, 659.25f, 783.99f, 1046.50f, 783.99f, 1046.50f};
                    float[] dur = {0.11f, 0.11f, 0.11f, 0.22f, 0.11f, 0.38f};
                    for (int n = 0; n < notas.length; n++) {
                        int samples = (int) (sampleRate * dur[n]);
                        short[] buf = new short[samples];
                        for (int i = 0; i < samples; i++) {
                            float env = 1f - ((float) i / samples) * 0.45f;
                            buf[i] = (short) (Math.sin(2.0 * Math.PI * notas[n] * ((float) i / sampleRate)) * 12000 * env);
                        }
                        device.writeSamples(buf, 0, samples);
                    }
                } else if (tipo == 7) {
                    float[] notas = {392.00f, 349.23f, 329.63f, 261.63f};
                    float[] dur = {0.16f, 0.16f, 0.16f, 0.42f};
                    for (int n = 0; n < notas.length; n++) {
                        int samples = (int) (sampleRate * dur[n]);
                        short[] buf = new short[samples];
                        for (int i = 0; i < samples; i++) {
                            float env = 1f - ((float) i / samples);
                            buf[i] = (short) (Math.sin(2.0 * Math.PI * notas[n] * ((float) i / sampleRate)) * 12000 * env);
                        }
                        device.writeSamples(buf, 0, samples);
                    }
                }
            } catch (Exception ignored) {
            } finally {
                if (device != null) {
                    try { device.dispose(); } catch (Exception ignored) {}
                }
            }
        }).start();
    }

    // =====================================================
    // CICLO PRINCIPAL DEL JUEGO
    // =====================================================
    @Override
    public void render() {
        float deltaTime = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);
        tiempoGlobal += deltaTime;
        if (tiempoInvulnerable > 0) tiempoInvulnerable -= deltaTime;
        if (flashGolpeBoss > 0) flashGolpeBoss -= deltaTime;
        if (cooldownAudioBtn > 0) cooldownAudioBtn -= deltaTime;
        if (cooldownToquePuzzle > 0) cooldownToquePuzzle -= deltaTime;

        if (estadoActual == EstadoJuego.MENU) {
            actualizarMenu(deltaTime);
            dibujarMenu();
        } else if (estadoActual == EstadoJuego.MINIJUEGO_ROMPECABEZAS) {
            actualizarRompecabezasReal(deltaTime);
            dibujarRompecabezasReal();
        } else if (estadoActual == EstadoJuego.MINIJUEGO_MEMORIA) {
            actualizarMinijuegoMemoria(deltaTime);
            dibujarMinijuegoMemoria();
        } else if (estadoActual == EstadoJuego.FASE_FINAL_CASTILLO) {
            actualizarFaseFinalCastillo(deltaTime);
            dibujarFaseFinalCastillo();
        } else if (estadoActual == EstadoJuego.GAME_OVER) {
            actualizarGameOver();
            dibujarGameOver();
        } else if (estadoActual == EstadoJuego.VICTORIA) {
            actualizarVictoria(deltaTime);
            dibujarVictoria();
        } else {
            handleInput(deltaTime);
            updatePhysics(deltaTime);
            updateAnimation(deltaTime);
            actualizarCamara();
            dibujarMundoJuego();
        }
    }

    private void actualizarCamara() {
        float objetivoCamX = posXPersonaje - ANCHO_PANTALLA * 0.32f;
        objetivoCamX = MathUtils.clamp(objetivoCamX, 0f, LARGO_MUNDO - ANCHO_PANTALLA);
        camaraX += (objetivoCamX - camaraX) * 0.12f;
        camera.position.set(camaraX + ANCHO_PANTALLA / 2f, ALTO_PANTALLA / 2f, 0);
        camera.update();
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height);
        hudCamera.setToOrtho(false, ANCHO_PANTALLA, ALTO_PANTALLA);
        hudCamera.update();
    }

    // =====================================================
    // 1. MENÚ PRINCIPAL CON PERSONALIZACIÓN
    // =====================================================
    private void actualizarMenu(float deltaTime) {
        if (MathUtils.random() < 0.25f) {
            crearDestellosArcoiris(MathUtils.random(100f, ANCHO_PANTALLA - 100f), MathUtils.random(200f, ALTO_PANTALLA - 100f), 1, 60f);
        }
        for (int i = destellos.size - 1; i >= 0; i--) {
            DestelloArcoiris d = destellos.get(i);
            d.x += d.vx * deltaTime;
            d.y += d.vy * deltaTime;
            d.vida -= deltaTime;
            if (d.vida <= 0f) destellos.removeIndex(i);
        }

        if (Gdx.input.justTouched()) {
            unprojectHUD(0, tempCoords);
            float tx = tempCoords.x;
            float ty = tempCoords.y;

            if (rectBtnSalirHUD.contains(tx, ty)) {
                juegoCerrado = true;
                Gdx.app.exit();
                return;
            }
            if (rectBtnSonidoHUD.contains(tx, ty) && cooldownAudioBtn <= 0f) {
                musicaActiva = !musicaActiva;
                cooldownAudioBtn = 0.25f;
                return;
            }
            if (rectBtnColor.contains(tx, ty)) {
                colorSeleccionadoIdx = (colorSeleccionadoIdx + 1) % coloresUnicornio.length;
                reproducirSfx(4);
                crearDestellosArcoiris(ANCHO_PANTALLA / 2f - 110f, 470f, 18, 220f);
                return;
            }
            if (rectBtnCorona.contains(tx, ty)) {
                tieneCorona = !tieneCorona;
                reproducirSfx(4);
                crearDestellosArcoiris(ANCHO_PANTALLA / 2f - 110f, 560f, 18, 220f);
                return;
            }
            if (rectBtnJugarMenu.contains(tx, ty)) {
                configurarFaseAventura();
                reproducirSfx(4);
            }
        }
    }

    private void dibujarMenu() {
        ScreenUtils.clear(0.12f, 0.08f, 0.24f, 1f);
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        batch.begin();
        if (fondo != null) {
            batch.draw(fondo, 0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.06f, 0.03f, 0.16f, 0.68f);
        shapeRenderer.rect(0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);

        for (DestelloArcoiris d : destellos) {
            shapeRenderer.setColor(d.color.r, d.color.g, d.color.b, Math.min(1f, d.vida * 2f));
            shapeRenderer.circle(d.x, d.y, d.radio);
        }

        shapeRenderer.setColor(Color.valueOf("#EC407A"));
        shapeRenderer.rect(rectBtnColor.x, rectBtnColor.y, rectBtnColor.width, rectBtnColor.height);

        shapeRenderer.setColor(Color.valueOf("#FFA000"));
        shapeRenderer.rect(rectBtnCorona.x, rectBtnCorona.y, rectBtnCorona.width, rectBtnCorona.height);

        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(rectBtnJugarMenu.x - 6, rectBtnJugarMenu.y - 6, rectBtnJugarMenu.width + 12, rectBtnJugarMenu.height + 12);
        shapeRenderer.setColor(Color.valueOf("#7C4DFF"));
        shapeRenderer.rect(rectBtnJugarMenu.x, rectBtnJugarMenu.y, rectBtnJugarMenu.width, rectBtnJugarMenu.height);

        shapeRenderer.setColor(musicaActiva ? Color.valueOf("#00897B") : Color.valueOf("#546E7A"));
        shapeRenderer.rect(rectBtnSonidoHUD.x, rectBtnSonidoHUD.y, rectBtnSonidoHUD.width, rectBtnSonidoHUD.height);
        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        float flotaY = MathUtils.sin(tiempoGlobal * 3f) * 16f;
        float uniX = ANCHO_PANTALLA / 2f - 230f;
        float uniY = 370f + flotaY;
        if (personajeWalk[0] != null) {
            batch.setColor(coloresUnicornio[colorSeleccionadoIdx]);
            batch.draw(personajeWalk[0], uniX, uniY, 240f, 220f);
            batch.setColor(Color.WHITE);
        }
        if (texPonyFree != null) {
            batch.draw(texPonyFree, ANCHO_PANTALLA / 2f + 30f, 375f - flotaY, 200f, 190f);
        }

        fontTitulo.setColor(Color.GOLD);
        glyphLayout.setText(fontTitulo, "UNICORNIO: AVENTURA Y MAGIA");
        fontTitulo.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 880f);

        fontHUD.setColor(Color.CYAN);
        glyphLayout.setText(fontHUD, "AVENTURA • ROMPECABEZAS 3x3 • MEMORIA DE CARTAS • REINO ARCOIRIS");
        fontHUD.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 775f);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, "COLOR: " + nombresColores[colorSeleccionadoIdx], rectBtnColor.x + 42f, rectBtnColor.y + 47f);
        fontMision.draw(batch, "CORONA: " + (tieneCorona ? "ACTIVADA" : "NINGUNA"), rectBtnCorona.x + 55f, rectBtnCorona.y + 47f);

        fontTitulo.setColor(Color.WHITE);
        glyphLayout.setText(fontTitulo, "JUGAR");
        fontTitulo.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, rectBtnJugarMenu.y + 82f);

        fontMision.draw(batch, musicaActiva ? "SONIDO" : "MUDO", rectBtnSonidoHUD.x + 22f, rectBtnSonidoHUD.y + 42f);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);
        batch.end();

        if (tieneCorona) {
            dibujarCoronaDorada(uniX + 125f, uniY + 212f, 1.15f);
        }
    }

    // =====================================================
    // 2. ROMPECABEZAS DESLIZANTE REAL 3x3 (8-PUZZLE)
    // =====================================================
    private void actualizarRompecabezasReal(float deltaTime) {
        for (int i = destellos.size - 1; i >= 0; i--) {
            DestelloArcoiris d = destellos.get(i);
            d.x += d.vx * deltaTime;
            d.y += d.vy * deltaTime;
            d.vida -= deltaTime;
            if (d.vida <= 0f) destellos.removeIndex(i);
        }

        if (Gdx.input.justTouched() && cooldownToquePuzzle <= 0f) {
            unprojectHUD(0, tempCoords);
            float tx = tempCoords.x;
            float ty = tempCoords.y;

            if (rectBtnSalirHUD.contains(tx, ty)) {
                juegoCerrado = true;
                Gdx.app.exit();
                return;
            }
            if (rectBtnSonidoHUD.contains(tx, ty)) {
                musicaActiva = !musicaActiva;
                cooldownToquePuzzle = 0.2f;
                return;
            }
            if (rectBtnMezclarPuzzle.contains(tx, ty)) {
                iniciarRompecabezasDeslizanteReal();
                return;
            }
            if (rectBtnResolverDemo.contains(tx, ty)) {
                for (int i = 0; i < 9; i++) tableroPuzzle[i] = i;
                estrellasPuntos += 800;
                iniciarMinijuegoMemoria();
                return;
            }

            int celdaTocada = -1;
            for (int i = 0; i < 9; i++) {
                if (celdasPuzzleRect[i].contains(tx, ty)) {
                    celdaTocada = i;
                    break;
                }
            }

            if (celdaTocada != -1 && tableroPuzzle[celdaTocada] != 8) {
                int hueco = -1;
                for (int i = 0; i < 9; i++) {
                    if (tableroPuzzle[i] == 8) {
                        hueco = i;
                        break;
                    }
                }

                int f1 = celdaTocada / 3, c1 = celdaTocada % 3;
                int f2 = hueco / 3, c2 = hueco % 3;
                boolean esAdyacente = (Math.abs(f1 - f2) + Math.abs(c1 - c2)) == 1;

                if (esAdyacente) {
                    tableroPuzzle[hueco] = tableroPuzzle[celdaTocada];
                    tableroPuzzle[celdaTocada] = 8;
                    movimientosPuzzle++;
                    cooldownToquePuzzle = 0.12f;
                    reproducirSfx(4);
                    vibrarCorto(30);
                    crearDestellosArcoiris(
                        celdasPuzzleRect[hueco].x + 105f,
                        celdasPuzzleRect[hueco].y + 105f,
                        12,
                        180f
                    );

                    boolean resuelto = true;
                    for (int i = 0; i < 9; i++) {
                        if (tableroPuzzle[i] != i) {
                            resuelto = false;
                            break;
                        }
                    }

                    if (resuelto) {
                        estrellasPuntos += 1200;
                        vibrarCorto(100);
                        iniciarMinijuegoMemoria();
                    }
                }
            }
        }
    }

    private void dibujarRompecabezasReal() {
        ScreenUtils.clear(0.08f, 0.04f, 0.18f, 1f);
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        batch.begin();
        if (fondo != null) {
            batch.setColor(0.35f, 0.30f, 0.55f, 1f);
            batch.draw(fondo, 0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        shapeRenderer.setColor(0.12f, 0.07f, 0.28f, 0.92f);
        shapeRenderer.rect(405f, 190f, 700f, 700f);

        shapeRenderer.setColor(0.12f, 0.07f, 0.28f, 0.92f);
        shapeRenderer.rect(1165f, 380f, 360f, 390f);

        for (int i = 0; i < 9; i++) {
            Rectangle r = celdasPuzzleRect[i];
            if (tableroPuzzle[i] == 8) {
                shapeRenderer.setColor(0.04f, 0.02f, 0.10f, 0.95f);
                shapeRenderer.rect(r.x, r.y, r.width, r.height);
            } else {
                boolean enSuLugar = (tableroPuzzle[i] == i);
                shapeRenderer.setColor(enSuLugar ? Color.GOLD : Color.WHITE);
                shapeRenderer.rect(r.x - 3f, r.y - 3f, r.width + 6f, r.height + 6f);
            }
        }

        shapeRenderer.setColor(Color.valueOf("#0288D1"));
        shapeRenderer.rect(rectBtnMezclarPuzzle.x, rectBtnMezclarPuzzle.y, rectBtnMezclarPuzzle.width, rectBtnMezclarPuzzle.height);

        shapeRenderer.setColor(Color.valueOf("#7B1FA2"));
        shapeRenderer.rect(rectBtnResolverDemo.x, rectBtnResolverDemo.y, rectBtnResolverDemo.width, rectBtnResolverDemo.height);

        shapeRenderer.setColor(musicaActiva ? Color.valueOf("#00897B") : Color.valueOf("#546E7A"));
        shapeRenderer.rect(rectBtnSonidoHUD.x, rectBtnSonidoHUD.y, rectBtnSonidoHUD.width, rectBtnSonidoHUD.height);

        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);

        for (DestelloArcoiris d : destellos) {
            shapeRenderer.setColor(d.color.r, d.color.g, d.color.b, Math.min(1f, d.vida * 2f));
            shapeRenderer.circle(d.x, d.y, d.radio);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        for (int i = 0; i < 9; i++) {
            int piezaId = tableroPuzzle[i];
            if (piezaId != 8) {
                Rectangle r = celdasPuzzleRect[i];
                batch.draw(regionesPuzzle[piezaId], r.x, r.y, r.width, r.height);
                fontMision.setColor(Color.WHITE);
                fontMision.draw(batch, String.valueOf(piezaId + 1), r.x + 12f, r.y + r.height - 10f);
            }
        }

        if (imagenPuzzleCompleta != null) {
            batch.draw(imagenPuzzleCompleta, 1190f, 405f, 310f, 310f);
        }

        fontHUD.setColor(Color.GOLD);
        glyphLayout.setText(fontHUD, "DESAFIO 1: DESLIZA LAS PIEZAS PARA ARMAR EL ROMPECABEZAS");
        fontHUD.draw(batch, glyphLayout, 60f, ALTO_PANTALLA - 45f);

        fontMision.setColor(Color.CYAN);
        fontMision.draw(batch, "TOCA UNA PIEZA JUNTO AL CUADRO NEGRO PARA DESLIZARLA  |  MOVIMIENTOS: " + movimientosPuzzle, 60f, ALTO_PANTALLA - 88f);

        fontMision.setColor(Color.GOLD);
        fontMision.draw(batch, "IMAGEN GUIA", 1255f, 752f);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, "MEZCLAR DE NUEVO", rectBtnMezclarPuzzle.x + 25f, rectBtnMezclarPuzzle.y + 48f);
        fontMision.draw(batch, "AUTO-COMPLETAR", rectBtnResolverDemo.x + 35f, rectBtnResolverDemo.y + 48f);
        fontMision.draw(batch, musicaActiva ? "SONIDO" : "MUDO", rectBtnSonidoHUD.x + 22f, rectBtnSonidoHUD.y + 42f);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);
        batch.end();
    }

    // =====================================================
    // 3. MEMORIA DE DOBLES CARTAS (8 CARTAS / 4 PAREJAS)
    // =====================================================
    private void actualizarMinijuegoMemoria(float deltaTime) {
        for (int i = destellos.size - 1; i >= 0; i--) {
            DestelloArcoiris d = destellos.get(i);
            d.x += d.vx * deltaTime;
            d.y += d.vy * deltaTime;
            d.vida -= deltaTime;
            if (d.vida <= 0f) destellos.removeIndex(i);
        }

        for (int i = 0; i < 8; i++) {
            boolean debeEstarArriba = cartaEmparejada[i] || (i == cartaVolteada1) || (i == cartaVolteada2);
            float objetivo = debeEstarArriba ? 1f : 0f;
            cartaAnimFlip[i] += (objetivo - cartaAnimFlip[i]) * Math.min(1f, deltaTime * 14f);
        }

        if (cartaVolteada1 != -1 && cartaVolteada2 != -1) {
            timerOcultarCartas -= deltaTime;
            if (timerOcultarCartas <= 0f) {
                cartaVolteada1 = -1;
                cartaVolteada2 = -1;
            }
            return;
        }

        if (Gdx.input.justTouched()) {
            unprojectHUD(0, tempCoords);
            float tx = tempCoords.x;
            float ty = tempCoords.y;

            if (rectBtnSalirHUD.contains(tx, ty)) {
                juegoCerrado = true;
                Gdx.app.exit();
                return;
            }
            if (rectBtnSonidoHUD.contains(tx, ty) && cooldownAudioBtn <= 0f) {
                musicaActiva = !musicaActiva;
                cooldownAudioBtn = 0.25f;
                return;
            }

            for (int i = 0; i < 8; i++) {
                if (!cartaEmparejada[i] && i != cartaVolteada1 && cartasRect[i].contains(tx, ty)) {
                    reproducirSfx(2);
                    vibrarCorto(25);
                    if (cartaVolteada1 == -1) {
                        cartaVolteada1 = i;
                    } else {
                        cartaVolteada2 = i;
                        if (cartasTipo[cartaVolteada1] == cartasTipo[cartaVolteada2]) {
                            cartaEmparejada[cartaVolteada1] = true;
                            cartaEmparejada[cartaVolteada2] = true;
                            estrellasPuntos += 300;
                            reproducirSfx(3);
                            vibrarCorto(55);
                            crearDestellosArcoiris(cartasRect[cartaVolteada1].x + 120f, cartasRect[cartaVolteada1].y + 145f, 22, 260f);
                            crearDestellosArcoiris(cartasRect[cartaVolteada2].x + 120f, cartasRect[cartaVolteada2].y + 145f, 22, 260f);
                            cartaVolteada1 = -1;
                            cartaVolteada2 = -1;

                            boolean todasListas = true;
                            for (boolean b : cartaEmparejada) if (!b) todasListas = false;
                            if (todasListas) {
                                iniciarFaseFinalCastillo();
                            }
                        } else {
                            timerOcultarCartas = 0.85f;
                        }
                    }
                    break;
                }
            }
        }
    }

    private void dibujarMinijuegoMemoria() {
        ScreenUtils.clear(0.11f, 0.05f, 0.25f, 1f);
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        batch.begin();
        if (fondo != null) {
            batch.setColor(0.45f, 0.35f, 0.70f, 1f);
            batch.draw(fondo, 0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        for (int i = 0; i < 8; i++) {
            Rectangle r = cartasRect[i];
            float escalaX = Math.max(0.08f, Math.abs(MathUtils.cos(cartaAnimFlip[i] * MathUtils.PI)));
            float anchoAnim = r.width * escalaX;
            float offsetX = (r.width - anchoAnim) / 2f;

            boolean caraVisible = cartaAnimFlip[i] > 0.5f;
            if (!caraVisible) {
                shapeRenderer.setColor(Color.GOLD);
                shapeRenderer.rect(r.x + offsetX - 4f, r.y - 4f, anchoAnim + 8f, r.height + 8f);
                shapeRenderer.setColor(Color.valueOf("#5E35B1"));
                shapeRenderer.rect(r.x + offsetX, r.y, anchoAnim, r.height);
            } else {
                shapeRenderer.setColor(cartaEmparejada[i] ? Color.GOLD : Color.CYAN);
                shapeRenderer.rect(r.x + offsetX - 5f, r.y - 5f, anchoAnim + 10f, r.height + 10f);
                shapeRenderer.setColor(Color.valueOf("#FFF8E1"));
                shapeRenderer.rect(r.x + offsetX, r.y, anchoAnim, r.height);
            }
        }

        shapeRenderer.setColor(musicaActiva ? Color.valueOf("#00897B") : Color.valueOf("#546E7A"));
        shapeRenderer.rect(rectBtnSonidoHUD.x, rectBtnSonidoHUD.y, rectBtnSonidoHUD.width, rectBtnSonidoHUD.height);
        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);

        for (DestelloArcoiris d : destellos) {
            shapeRenderer.setColor(d.color.r, d.color.g, d.color.b, Math.min(1f, d.vida * 2f));
            shapeRenderer.circle(d.x, d.y, d.radio);
        }
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        for (int i = 0; i < 8; i++) {
            Rectangle r = cartasRect[i];
            float escalaX = Math.max(0.08f, Math.abs(MathUtils.cos(cartaAnimFlip[i] * MathUtils.PI)));
            float anchoAnim = r.width * escalaX;
            float offsetX = (r.width - anchoAnim) / 2f;

            if (cartaAnimFlip[i] <= 0.5f) {
                if (texturaEstrellaPoder != null) {
                    batch.draw(texturaEstrellaPoder, r.x + offsetX + anchoAnim * 0.25f, r.y + 95f, anchoAnim * 0.5f, 95f);
                }
            } else {
                Texture icono = personajeWalk[0];
                if (cartasTipo[i] == 1 && texPonyFree != null) icono = texPonyFree;
                else if (cartasTipo[i] == 2 && texMagicKey != null) icono = texMagicKey;
                else if (cartasTipo[i] == 3 && texturaEstrellaPoder != null) icono = texturaEstrellaPoder;

                if (icono != null) {
                    if (cartasTipo[i] == 0) batch.setColor(coloresUnicornio[colorSeleccionadoIdx]);
                    batch.draw(icono, r.x + offsetX + anchoAnim * 0.12f, r.y + 55f, anchoAnim * 0.76f, 180f);
                    batch.setColor(Color.WHITE);
                }
            }
        }

        fontTitulo.setColor(Color.GOLD);
        glyphLayout.setText(fontTitulo, "DESAFIO 2: DOBLES CARTAS MAGICAS");
        fontTitulo.draw(batch, glyphLayout, 60f, ALTO_PANTALLA - 38f);

        fontHUD.setColor(Color.CYAN);
        fontHUD.draw(batch, "TOCA DOS CARTAS PARA ENCONTRAR LAS 4 PAREJAS  |  PUNTOS: " + estrellasPuntos, 60f, ALTO_PANTALLA - 115f);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, musicaActiva ? "SONIDO" : "MUDO", rectBtnSonidoHUD.x + 22f, rectBtnSonidoHUD.y + 42f);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);
        batch.end();
    }

    // =====================================================
    // 4. FASE FINAL: REINO DEL ARCOÍRIS Y PORTAL DORADO
    // =====================================================
    private void actualizarFaseFinalCastillo(float deltaTime) {
        handleInput(deltaTime);

        posXPersonaje = MathUtils.clamp(posXPersonaje, 60f, ANCHO_PANTALLA - ancho - 60f);

        if (estaSaltando) {
            velocidadY += GRAVEDAD * deltaTime;
            posYPersonaje += velocidadY * deltaTime;
            if (posYPersonaje <= SUELO_BASE_Y) {
                posYPersonaje = SUELO_BASE_Y;
                velocidadY = 0f;
                estaSaltando = false;
                saltosRealizados = 0;
            }
        }
        updateAnimation(deltaTime);

        float destinoPonyX = mirandoDerecha ? (posXPersonaje - 160f) : (posXPersonaje + ancho + 15f);
        ponyAmigoX += (destinoPonyX - ponyAmigoX) * 0.1f;
        ponyAmigoY = posYPersonaje;
        ponyMiraDerecha = (posXPersonaje > ponyAmigoX);

        Rectangle rectJugador = new Rectangle(posXPersonaje + 20f, posYPersonaje, ancho - 40f, estaAgachado ? altoCrouch : altoNormal);

        for (int i = estrellasFinales.size - 1; i >= 0; i--) {
            Rectangle est = estrellasFinales.get(i);
            if (rectJugador.overlaps(est)) {
                estrellasPuntos += 250;
                reproducirSfx(4);
                vibrarCorto(30);
                crearDestellosArcoiris(est.x + 35f, est.y + 35f, 25, 280f);
                estrellasFinales.removeIndex(i);
            }
        }

        for (int i = destellos.size - 1; i >= 0; i--) {
            DestelloArcoiris d = destellos.get(i);
            d.x += d.vx * deltaTime;
            d.y += d.vy * deltaTime;
            d.vida -= deltaTime;
            if (d.vida <= 0f) destellos.removeIndex(i);
        }

        if (rectJugador.overlaps(rectPortalCastillo)) {
            estrellasPuntos += 1500;
            estadoActual = EstadoJuego.VICTORIA;
            reproducirSfx(6);
            vibrarCorto(140);
        }
    }

    private void dibujarFaseFinalCastillo() {
        ScreenUtils.clear(0.16f, 0.08f, 0.34f, 1f);
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        batch.begin();
        if (fondo != null) {
            batch.draw(fondo, 0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Arcoíris gigante en el cielo
        Color[] arcoiris = {
            Color.valueOf("#FF5252"), Color.valueOf("#FFAB40"),
            Color.valueOf("#FFD740"), Color.valueOf("#69F0AE"),
            Color.valueOf("#40C4FF"), Color.valueOf("#E040FB")
        };
        for (int c = 0; c < arcoiris.length; c++) {
            shapeRenderer.setColor(arcoiris[c].r, arcoiris[c].g, arcoiris[c].b, 0.55f);
            shapeRenderer.arc(ANCHO_PANTALLA / 2f, SUELO_BASE_Y, 680f - c * 28f, 0f, 180f, 60);
        }

        // Portal Dorado Final
        float pulso = MathUtils.sin(tiempoGlobal * 6f) * 14f;
        float px = rectPortalCastillo.x + rectPortalCastillo.width / 2f;
        float py = rectPortalCastillo.y + rectPortalCastillo.height / 2f;
        shapeRenderer.setColor(1f, 0.84f, 0f, 0.45f);
        shapeRenderer.circle(px, py, 130f + pulso);
        shapeRenderer.setColor(1f, 1f, 0.75f, 0.85f);
        shapeRenderer.circle(px, py, 85f - pulso * 0.4f);

        for (DestelloArcoiris d : destellos) {
            shapeRenderer.setColor(d.color.r, d.color.g, d.color.b, Math.min(1f, d.vida * 2f));
            shapeRenderer.circle(d.x, d.y, d.radio);
        }

        shapeRenderer.setColor(musicaActiva ? Color.valueOf("#00897B") : Color.valueOf("#546E7A"));
        shapeRenderer.rect(rectBtnSonidoHUD.x, rectBtnSonidoHUD.y, rectBtnSonidoHUD.width, rectBtnSonidoHUD.height);
        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        for (int i = 0; i < estrellasFinales.size; i++) {
            Rectangle r = estrellasFinales.get(i);
            float flota = MathUtils.sin(tiempoGlobal * 5f + i) * 12f;
            if (texturaEstrellaPoder != null) {
                batch.draw(texturaEstrellaPoder, r.x, r.y + flota, r.width, r.height);
            }
        }

        if (texPonyFree != null) {
            float saltoPony = Math.abs(MathUtils.sin(tiempoGlobal * 7f)) * 15f;
            batch.draw(texPonyFree, ponyAmigoX, ponyAmigoY + saltoPony, 150f, 140f,
                0, 0, texPonyFree.getWidth(), texPonyFree.getHeight(), ponyMiraDerecha, false);
        }

        float altoActual = estaAgachado ? altoCrouch : altoNormal;
        if (personajeActual != null) {
            batch.setColor(coloresUnicornio[colorSeleccionadoIdx]);
            batch.draw(personajeActual, posXPersonaje, posYPersonaje, ancho, altoActual,
                0, 0, personajeActual.getWidth(), personajeActual.getHeight(), !mirandoDerecha, false);
            batch.setColor(Color.WHITE);
        }

        fontTitulo.setColor(Color.GOLD);
        glyphLayout.setText(fontTitulo, "¡EL ARCOIRIS HA VUELTO AL REINO!");
        fontTitulo.draw(batch, glyphLayout, 60f, ALTO_PANTALLA - 42f);

        fontHUD.setColor(Color.WHITE);
        fontHUD.draw(batch, "ATRAPA LAS ESTRELLAS DE CELEBRACION Y ENTRA AL PORTAL DORADO  |  PTS: " + estrellasPuntos, 60f, ALTO_PANTALLA - 115f);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, musicaActiva ? "SONIDO" : "MUDO", rectBtnSonidoHUD.x + 22f, rectBtnSonidoHUD.y + 42f);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);

        dibujarBoton(rectBtnIzquierda, botonIzquierdaActivo, btnIzquierdaActivo, btnIzquierdaInactivo);
        dibujarBoton(rectBtnDerecha, botonDerechaActivo, btnDerechaActivo, btnDerechaInactivo);
        dibujarBoton(rectBtnArriba, botonArribaActivo, btnArribaActivo, btnArribaInactivo);
        batch.end();

        if (tieneCorona) {
            float coronaX = mirandoDerecha ? (posXPersonaje + 102f) : (posXPersonaje + 88f);
            dibujarCoronaDorada(coronaX, posYPersonaje + altoActual - 6f, 0.85f);
        }
    }

    // =====================================================
    // 5. GAME OVER Y PANTALLA FINAL DE VICTORIA
    // =====================================================
    private void actualizarGameOver() {
        if (Gdx.input.justTouched()) {
            unprojectHUD(0, tempCoords);
            if (rectBtnSalirHUD.contains(tempCoords.x, tempCoords.y)) {
                juegoCerrado = true;
                Gdx.app.exit();
                return;
            }
            if (rectBtnReintentar.contains(tempCoords.x, tempCoords.y)) {
                configurarFaseAventura();
                reproducirSfx(4);
            }
        }
    }

    private void dibujarGameOver() {
        ScreenUtils.clear(0.14f, 0.04f, 0.14f, 1f);
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.10f, 0.03f, 0.14f, 1f);
        shapeRenderer.rect(0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);

        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(rectBtnReintentar.x - 5, rectBtnReintentar.y - 5, rectBtnReintentar.width + 10, rectBtnReintentar.height + 10);
        shapeRenderer.setColor(Color.valueOf("#43A047"));
        shapeRenderer.rect(rectBtnReintentar.x, rectBtnReintentar.y, rectBtnReintentar.width, rectBtnReintentar.height);

        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);
        shapeRenderer.end();

        batch.begin();
        if (texShadowBoss != null) {
            batch.draw(texShadowBoss, ANCHO_PANTALLA / 2f - 125f, 430f, 250f, 230f);
        }

        fontTitulo.setColor(Color.valueOf("#FF5252"));
        glyphLayout.setText(fontTitulo, "¡INTENTALO DE NUEVO!");
        fontTitulo.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 840f);

        fontHUD.setColor(Color.GOLD);
        glyphLayout.setText(fontHUD, "PUNTAJE ALCANZADO: " + estrellasPuntos + " PUNTOS");
        fontHUD.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 730f);

        fontTitulo.setColor(Color.WHITE);
        glyphLayout.setText(fontTitulo, "REINTENTAR");
        fontTitulo.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, rectBtnReintentar.y + 82f);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);
        batch.end();
    }

    private void actualizarVictoria(float deltaTime) {
        if (MathUtils.random() < 0.45f) {
            crearDestellosArcoiris(MathUtils.random(150f, ANCHO_PANTALLA - 150f), MathUtils.random(250f, ALTO_PANTALLA - 150f), 2, 120f);
        }
        for (int i = destellos.size - 1; i >= 0; i--) {
            DestelloArcoiris d = destellos.get(i);
            d.x += d.vx * deltaTime;
            d.y += d.vy * deltaTime;
            d.vida -= deltaTime;
            if (d.vida <= 0f) destellos.removeIndex(i);
        }

        if (Gdx.input.justTouched()) {
            unprojectHUD(0, tempCoords);
            if (rectBtnSalirHUD.contains(tempCoords.x, tempCoords.y)) {
                juegoCerrado = true;
                Gdx.app.exit();
                return;
            }
            if (rectBtnReintentar.contains(tempCoords.x, tempCoords.y)) {
                estadoActual = EstadoJuego.MENU;
            }
        }
    }

    private void dibujarVictoria() {
        ScreenUtils.clear(0.14f, 0.06f, 0.28f, 1f);
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        batch.begin();
        if (fondo != null) {
            batch.setColor(0.75f, 0.95f, 1f, 1f);
            batch.draw(fondo, 0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
            batch.setColor(1f, 1f, 1f, 1f);
        }
        batch.end();

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Panel Diploma de Victoria
        shapeRenderer.setColor(0.08f, 0.04f, 0.22f, 0.82f);
        shapeRenderer.rect(320f, 170f, ANCHO_PANTALLA - 640f, ALTO_PANTALLA - 260f);

        for (DestelloArcoiris d : destellos) {
            shapeRenderer.setColor(d.color.r, d.color.g, d.color.b, Math.min(1f, d.vida * 2f));
            shapeRenderer.circle(d.x, d.y, d.radio);
        }

        // Botón Jugar de Nuevo
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(rectBtnReintentar.x - 5, rectBtnReintentar.y - 5, rectBtnReintentar.width + 10, rectBtnReintentar.height + 10);
        shapeRenderer.setColor(Color.valueOf("#7C4DFF"));
        shapeRenderer.rect(rectBtnReintentar.x, rectBtnReintentar.y, rectBtnReintentar.width, rectBtnReintentar.height);

        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        float salto = Math.abs(MathUtils.sin(tiempoGlobal * 6f)) * 22f;
        float uniX = ANCHO_PANTALLA / 2f - 240f;
        float uniY = 380f + salto;
        if (personajeWalk[0] != null) {
            batch.setColor(coloresUnicornio[colorSeleccionadoIdx]);
            batch.draw(personajeWalk[0], uniX, uniY, 240f, 220f);
            batch.setColor(Color.WHITE);
        }
        if (texPonyFree != null) {
            batch.draw(texPonyFree, ANCHO_PANTALLA / 2f + 30f, 380f + salto, 210f, 200f);
        }

        fontTitulo.setColor(Color.GOLD);
        glyphLayout.setText(fontTitulo, "¡FELICIDADES, GRAN GUARDIAN!");
        fontTitulo.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 890f);

        fontHUD.setColor(Color.CYAN);
        glyphLayout.setText(fontHUD, "COMPLETASTE LA AVENTURA, EL ROMPECABEZAS Y LAS DOBLES CARTAS");
        fontHUD.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 795f);

        fontHUD.setColor(Color.GOLD);
        glyphLayout.setText(fontHUD, "PUNTAJE FINAL: " + estrellasPuntos + " ESTRELLAS");
        fontHUD.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, 725f);

        fontTitulo.setColor(Color.WHITE);
        glyphLayout.setText(fontTitulo, "JUGAR DE NUEVO");
        fontTitulo.draw(batch, glyphLayout, (ANCHO_PANTALLA - glyphLayout.width) / 2f, rectBtnReintentar.y + 82f);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);
        batch.end();

        if (tieneCorona) {
            dibujarCoronaDorada(uniX + 125f, uniY + 212f, 1.15f);
        }
    }

    // =====================================================
    // 6. DIBUJAR MUNDO DE AVENTURA (FASE 1)
    // =====================================================
    private void dibujarMundoJuego() {
        ScreenUtils.clear(0.12f, 0.08f, 0.24f, 1f);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        shapeRenderer.setProjectionMatrix(camera.combined);

        batch.begin();
        if (fondo != null) {
            batch.draw(fondo, 0, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
            batch.draw(fondo, ANCHO_PANTALLA, 0, ANCHO_PANTALLA, ALTO_PANTALLA, 0, 0, fondo.getWidth(), fondo.getHeight(), true, false);
            batch.draw(fondo, ANCHO_PANTALLA * 2f, 0, ANCHO_PANTALLA, ALTO_PANTALLA);
        }

        for (PlataformaNube plat : plataformas) {
            if (texturaNube != null) {
                batch.draw(texturaNube, plat.bounds.x, plat.bounds.y, plat.bounds.width, plat.bounds.height);
            }
        }

        for (int i = 0; i < 4; i++) {
            if (!gemasRecolectadas[i]) {
                Rectangle r = rectGemasMundo[i];
                float flotaY = MathUtils.sin(tiempoGlobal * 4f + i) * 12f;
                Texture texGema = (texMagicKey != null) ? texMagicKey : texturaEstrellaPoder;
                if (texGema != null) {
                    batch.draw(texGema, r.x, r.y + flotaY, r.width, r.height);
                }
            }
        }

        if (vidaBoss > 0) {
            float flotaBossY = MathUtils.sin(tiempoGlobal * 3.2f) * 42f;
            rectBoss.y = 330f + flotaBossY;
            if (texShadowBoss != null) {
                if (flashGolpeBoss > 0f) batch.setColor(1f, 0.35f, 0.35f, 1f);
                batch.draw(texShadowBoss, rectBoss.x, rectBoss.y, rectBoss.width, rectBoss.height);
                batch.setColor(1f, 1f, 1f, 1f);
            }
        }

        if (!tienePoniAliado && texPonyCaged != null) {
            batch.draw(texPonyCaged, rectJaulaPoni.x, rectJaulaPoni.y, rectJaulaPoni.width, rectJaulaPoni.height);
        }

        if (tienePoniAliado && texPonyFree != null) {
            float saltoFeliz = Math.abs(MathUtils.sin(tiempoGlobal * 7f)) * 16f;
            batch.draw(
                texPonyFree,
                ponyAmigoX, ponyAmigoY + saltoFeliz, 150f, 140f,
                0, 0, texPonyFree.getWidth(), texPonyFree.getHeight(),
                ponyMiraDerecha, false
            );
        }

        for (Proyectil p : proyectiles) {
            if (p.esDelJugador && texturaEstrellaPoder != null) {
                if (p.esDelAliado) batch.setColor(1f, 0.9f, 0.4f, 1f);
                batch.draw(
                    texturaEstrellaPoder,
                    p.bounds.x, p.bounds.y, p.bounds.width, p.bounds.height,
                    0, 0, texturaEstrellaPoder.getWidth(), texturaEstrellaPoder.getHeight(),
                    p.vx < 0, false
                );
                batch.setColor(1f, 1f, 1f, 1f);
            }
        }

        float altoActual = estaAgachado ? altoCrouch : altoNormal;
        boolean visible = (tiempoInvulnerable <= 0f) || ((int) (tiempoInvulnerable * 16f) % 2 == 0);
        if (personajeActual != null && visible) {
            Color cBase = coloresUnicornio[colorSeleccionadoIdx];
            if (tiempoInvulnerable > 1.15f) batch.setColor(1f, 0.45f, 0.45f, 1f);
            else batch.setColor(cBase);

            batch.draw(
                personajeActual,
                posXPersonaje, posYPersonaje, ancho, altoActual,
                0, 0, personajeActual.getWidth(), personajeActual.getHeight(),
                !mirandoDerecha, false
            );
            batch.setColor(Color.WHITE);
        }

        batch.end();

        if (tieneCorona && visible) {
            float coronaX = mirandoDerecha ? (posXPersonaje + 102f) : (posXPersonaje + 88f);
            float coronaY = posYPersonaje + altoActual - 6f;
            dibujarCoronaDorada(coronaX, coronaY, 0.85f);
        }

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        if (pasoFase1 == 4) {
            float pulsoPortal = MathUtils.sin(tiempoGlobal * 6f) * 14f;
            float px = rectPortalMinijuegos.x + rectPortalMinijuegos.width / 2f;
            float py = rectPortalMinijuegos.y + rectPortalMinijuegos.height / 2f;
            shapeRenderer.setColor(0.55f, 0.25f, 1f, 0.45f);
            shapeRenderer.circle(px, py, 115f + pulsoPortal);
            shapeRenderer.setColor(0.25f, 0.95f, 1f, 0.80f);
            shapeRenderer.circle(px, py, 75f - pulsoPortal * 0.5f);
        }

        for (DestelloArcoiris d : destellos) {
            shapeRenderer.setColor(d.color.r, d.color.g, d.color.b, Math.min(1f, d.vida * 2f));
            shapeRenderer.circle(d.x, d.y, d.radio);
        }

        for (Proyectil p : proyectiles) {
            if (!p.esDelJugador) {
                shapeRenderer.setColor(0.55f, 0.1f, 0.85f, 0.9f);
                shapeRenderer.circle(p.bounds.x + p.bounds.width * 0.5f, p.bounds.y + p.bounds.height * 0.5f, 26f);
                shapeRenderer.setColor(0.9f, 0.5f, 1f, 0.9f);
                shapeRenderer.circle(p.bounds.x + p.bounds.width * 0.5f, p.bounds.y + p.bounds.height * 0.5f, 12f);
            }
        }

        if (estaAgachado) {
            float pulso = MathUtils.sin(tiempoGlobal * 10f) * 6f;
            shapeRenderer.setColor(0.35f, 0.85f, 1f, 0.32f);
            shapeRenderer.circle(posXPersonaje + ancho * 0.5f, posYPersonaje + altoActual * 0.55f, 108f + pulso);
        }

        if (vidaBoss > 0 && pasoFase1 >= 2) {
            float bx = rectBoss.x + 20f;
            float by = rectBoss.y + rectBoss.height + 15f;
            shapeRenderer.setColor(Color.DARK_GRAY);
            shapeRenderer.rect(bx, by, 210f, 18f);
            shapeRenderer.setColor(Color.MAGENTA);
            shapeRenderer.rect(bx, by, 210f * ((float) vidaBoss / vidaBossMax), 18f);
        }

        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        // --- HUD FIJO EN PANTALLA ---
        hudCamera.update();
        batch.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.setProjectionMatrix(hudCamera.combined);

        Gdx.gl.glEnable(GL20.GL_BLEND);
        Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(0.08f, 0.04f, 0.18f, 0.78f);
        shapeRenderer.rect(35, ALTO_PANTALLA - 115, ANCHO_PANTALLA - 70, 90);

        for (int v = 0; v < vidasMax; v++) {
            Color cCor = (v < vidas) ? Color.valueOf("#FF3D57") : Color.valueOf("#37474F");
            dibujarCorazon(630f + v * 46f, ALTO_PANTALLA - 52f, 16f, cCor);
        }

        shapeRenderer.setColor(musicaActiva ? Color.valueOf("#00897B") : Color.valueOf("#546E7A"));
        shapeRenderer.rect(rectBtnSonidoHUD.x, rectBtnSonidoHUD.y, rectBtnSonidoHUD.width, rectBtnSonidoHUD.height);

        shapeRenderer.setColor(Color.valueOf("#E53935"));
        shapeRenderer.rect(rectBtnSalirHUD.x, rectBtnSalirHUD.y, rectBtnSalirHUD.width, rectBtnSalirHUD.height);
        shapeRenderer.end();
        Gdx.gl.glDisable(GL20.GL_BLEND);

        batch.begin();
        String textoMision;
        if (pasoFase1 == 1) {
            int c = (gemasRecolectadas[0] ? 1 : 0) + (gemasRecolectadas[1] ? 1 : 0)
                + (gemasRecolectadas[2] ? 1 : 0) + (gemasRecolectadas[3] ? 1 : 0);
            textoMision = "MISION 1: RECOGE LAS 4 LLAVES DEL BOSQUE (" + c + "/4)";
        } else if (pasoFase1 == 2) {
            textoMision = "MISION 2: DERROTA AL GUARDIAN DE LAS SOMBRAS CON TU RAYO!";
        } else if (pasoFase1 == 3) {
            textoMision = "MISION 3: DISPARA A LA JAULA PARA RESCATAR AL PONI!";
        } else {
            textoMision = "¡ENTRA AL PORTAL CELESTE DE LA DERECHA PARA EL ROMPECABEZAS Y CARTAS!";
        }

        fontHUD.setColor(Color.WHITE);
        fontHUD.draw(batch, "BOSQUE ENCANTADO", 55, ALTO_PANTALLA - 40);

        fontHUD.setColor(Color.GOLD);
        fontHUD.draw(batch, "PTS: " + estrellasPuntos, 845, ALTO_PANTALLA - 40);

        fontMision.setColor(Color.GOLD);
        fontMision.draw(batch, textoMision, 55, ALTO_PANTALLA - 82);

        fontMision.setColor(Color.WHITE);
        fontMision.draw(batch, musicaActiva ? "SONIDO" : "MUDO", rectBtnSonidoHUD.x + 22f, rectBtnSonidoHUD.y + 42f);
        fontMision.draw(batch, "SALIR", rectBtnSalirHUD.x + 36f, rectBtnSalirHUD.y + 42f);

        dibujarBoton(rectBtnIzquierda, botonIzquierdaActivo, btnIzquierdaActivo, btnIzquierdaInactivo);
        dibujarBoton(rectBtnDerecha, botonDerechaActivo, btnDerechaActivo, btnDerechaInactivo);
        dibujarBoton(rectBtnAbajo, botonAbajoActivo, btnAbajoActivo, btnAbajoInactivo);
        dibujarBoton(rectBtnArriba, botonArribaActivo, btnArribaActivo, btnArribaInactivo);
        dibujarBoton(rectBtnPoder, botonPoderActivo, btnPoderActivo, btnPoderInactivo);
        batch.end();
    }

    private void dibujarCoronaDorada(float cx, float cy, float escala) {
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.GOLD);
        float w = 44f * escala;
        float h = 26f * escala;
        shapeRenderer.rect(cx - w / 2f, cy, w, h * 0.45f);
        shapeRenderer.triangle(cx - w / 2f, cy + h * 0.45f, cx - w * 0.25f, cy + h * 0.45f, cx - w * 0.42f, cy + h);
        shapeRenderer.triangle(cx - w * 0.16f, cy + h * 0.45f, cx + w * 0.16f, cy + h * 0.45f, cx, cy + h * 1.18f);
        shapeRenderer.triangle(cx + w * 0.25f, cy + h * 0.45f, cx + w / 2f, cy + h * 0.45f, cx + w * 0.42f, cy + h);

        shapeRenderer.setColor(Color.valueOf("#FF1744"));
        shapeRenderer.circle(cx, cy + h * 0.25f, 4f * escala);
        shapeRenderer.end();
    }

    private void dibujarCorazon(float cx, float cy, float tam, Color color) {
        shapeRenderer.setColor(color);
        float r = tam * 0.52f;
        shapeRenderer.circle(cx - r * 0.85f, cy + r * 0.35f, r);
        shapeRenderer.circle(cx + r * 0.85f, cy + r * 0.35f, r);
        shapeRenderer.triangle(
            cx - tam * 0.96f, cy + r * 0.15f,
            cx + tam * 0.96f, cy + r * 0.15f,
            cx, cy - tam * 1.05f
        );
    }

    private void dibujarBoton(Rectangle rect, boolean activo, Texture texActiva, Texture texInactiva) {
        if (activo && texActiva != null) {
            batch.setColor(1f, 1f, 1f, 1f);
            batch.draw(texActiva, rect.x, rect.y, rect.width, rect.height);
        } else if (!activo && texInactiva != null) {
            batch.setColor(1f, 1f, 1f, 1f);
            batch.draw(texInactiva, rect.x, rect.y, rect.width, rect.height);
        } else if (texActiva != null) {
            batch.setColor(1f, 1f, 1f, 0.55f);
            batch.draw(texActiva, rect.x, rect.y, rect.width, rect.height);
            batch.setColor(1f, 1f, 1f, 1f);
        }
    }

    // =====================================================
    // ENTRADAS Y FÍSICA DE LA AVENTURA
    // =====================================================
    private void handleInput(float deltaTime) {
        seEstaMoviendo = false;
        estaAgachado = false;

        botonIzquierdaActivo = false;
        botonDerechaActivo = false;
        botonArribaActivo = false;
        botonAbajoActivo = false;
        botonPoderActivo = false;

        if (cooldownPoder > 0) cooldownPoder -= deltaTime;

        for (int i = 0; i < 10; i++) {
            if (Gdx.input.isTouched(i)) {
                unprojectHUD(i, tempCoords);
                float screenX = tempCoords.x;
                float screenY = tempCoords.y;

                if (rectBtnSalirHUD.contains(screenX, screenY)) {
                    juegoCerrado = true;
                    Gdx.app.exit();
                    return;
                }
                if (rectBtnSonidoHUD.contains(screenX, screenY) && cooldownAudioBtn <= 0f) {
                    musicaActiva = !musicaActiva;
                    cooldownAudioBtn = 0.25f;
                }

                if (rectBtnIzquierda.contains(screenX, screenY)) botonIzquierdaActivo = true;
                if (rectBtnDerecha.contains(screenX, screenY)) botonDerechaActivo = true;
                if (rectBtnArriba.contains(screenX, screenY)) botonArribaActivo = true;
                if (rectBtnAbajo.contains(screenX, screenY)) botonAbajoActivo = true;
                if (rectBtnPoder.contains(screenX, screenY)) botonPoderActivo = true;
            }
        }

        boolean moverIzq = Gdx.input.isKeyPressed(Input.Keys.LEFT) || botonIzquierdaActivo;
        boolean moverDer = Gdx.input.isKeyPressed(Input.Keys.RIGHT) || botonDerechaActivo;
        boolean agacharsePresionado = Gdx.input.isKeyPressed(Input.Keys.DOWN) || botonAbajoActivo;
        boolean poderPresionado = Gdx.input.isKeyPressed(Input.Keys.SPACE) || botonPoderActivo;

        boolean saltarJustPressed = Gdx.input.isKeyJustPressed(Input.Keys.UP) || (botonArribaActivo && !arribaPresionadoAnterior);
        arribaPresionadoAnterior = botonArribaActivo;

        float limiteDerecho = (pasoFase1 == 1) ? 2850f : (LARGO_MUNDO - ancho - 60f);

        if (moverIzq) {
            posXPersonaje -= velocidadMovimiento * deltaTime;
            if (posXPersonaje < 40f) posXPersonaje = 40f;
            seEstaMoviendo = true;
            mirandoDerecha = false;
        }

        if (moverDer) {
            posXPersonaje += velocidadMovimiento * deltaTime;
            if (posXPersonaje > limiteDerecho) posXPersonaje = limiteDerecho;
            seEstaMoviendo = true;
            mirandoDerecha = true;
        }

        if (saltarJustPressed && saltosRealizados < MAX_SALTOS) {
            estaSaltando = true;
            saltosRealizados++;
            velocidadY = (saltosRealizados == 1) ? VELOCIDAD_SALTO : VELOCIDAD_SALTO * 0.88f;
            jumpFrameIndex = 0;
            tiempoAnimacion = 0;
            if (personajeJump[0] != null) personajeActual = personajeJump[0];
            reproducirSfx(1);

            if (saltosRealizados == 2) {
                crearDestellosArcoiris(posXPersonaje + ancho * 0.5f, posYPersonaje + 15f, 16, 220f);
            }
        }

        if (!estaSaltando && agacharsePresionado) {
            estaAgachado = true;
            tiempoAnimacion = 0;
            if (personajeCrouch[0] != null) personajeActual = personajeCrouch[0];
        }

        if (poderPresionado && cooldownPoder <= 0f) {
            float origenX = mirandoDerecha ? (posXPersonaje + ancho - 25f) : (posXPersonaje - 65f);
            float origenY = posYPersonaje + (estaAgachado ? altoCrouch * 0.65f : altoNormal * 0.68f);
            proyectiles.add(new Proyectil(origenX, origenY, 95f, 55f, mirandoDerecha ? 860f : -860f, 0f, true, false));
            crearDestellosArcoiris(origenX + 30f, origenY + 25f, 8, 150f);
            reproducirSfx(2);

            if (tienePoniAliado) {
                float aliadoX = ponyMiraDerecha ? (ponyAmigoX + 135f) : (ponyAmigoX - 45f);
                proyectiles.add(new Proyectil(aliadoX, ponyAmigoY + 85f, 65f, 40f, mirandoDerecha ? 820f : -820f, 0f, true, true));
            }
            cooldownPoder = 0.25f;
        }

        if (!seEstaMoviendo && !estaSaltando && !estaAgachado) {
            frameActual = 0;
            tiempoAnimacion = 0;
            if (personajeWalk[0] != null) personajeActual = personajeWalk[0];
        }
    }

    private void updatePhysics(float deltaTime) {
        for (PlataformaNube plat : plataformas) {
            float anteriorX = plat.bounds.x;
            if (plat.rangoX > 0f) {
                plat.bounds.x = plat.baseX + MathUtils.sin(tiempoGlobal * plat.velocidad) * plat.rangoX;
            }
            plat.deltaXActual = plat.bounds.x - anteriorX;
        }

        if (seEstaMoviendo || estaSaltando) {
            timerEstela += deltaTime;
            if (timerEstela >= 0.06f) {
                timerEstela = 0f;
                float estelaX = mirandoDerecha ? posXPersonaje + 25f : posXPersonaje + ancho - 25f;
                crearDestellosArcoiris(estelaX, posYPersonaje + 45f, 1, 70f);
            }
        }

        for (int i = destellos.size - 1; i >= 0; i--) {
            DestelloArcoiris d = destellos.get(i);
            d.x += d.vx * deltaTime;
            d.y += d.vy * deltaTime;
            d.vida -= deltaTime;
            if (d.vida <= 0f) destellos.removeIndex(i);
        }

        float altoActual = estaAgachado ? altoCrouch : altoNormal;
        Rectangle rectJugador = new Rectangle(posXPersonaje + 25f, posYPersonaje, ancho - 50f, altoActual);

        if (pasoFase1 == 1) {
            int completadas = 0;
            for (int i = 0; i < 4; i++) {
                if (!gemasRecolectadas[i] && rectJugador.overlaps(rectGemasMundo[i])) {
                    gemasRecolectadas[i] = true;
                    estrellasPuntos += 200;
                    reproducirSfx(4);
                    vibrarCorto(35);
                    crearDestellosArcoiris(rectGemasMundo[i].x + 35f, rectGemasMundo[i].y + 35f, 22, 260f);
                }
                if (gemasRecolectadas[i]) completadas++;
            }
            if (completadas == 4) {
                pasoFase1 = 2;
                reproducirSfx(3);
            }
        }

        if (pasoFase1 == 2 && vidaBoss > 0 && posXPersonaje > 2400f) {
            timerAtaqueBoss += deltaTime;
            if (timerAtaqueBoss >= 2.0f) {
                timerAtaqueBoss = 0f;
                float objetivoY = MathUtils.randomBoolean() ? (SUELO_BASE_Y + 45f) : (SUELO_BASE_Y + 170f);
                proyectiles.add(new Proyectil(rectBoss.x - 20f, objetivoY, 50f, 50f, -540f, 0f, false, false));
            }
        }

        // Al entrar al Portal Celeste después de rescatar al Poni, inicia el Rompecabezas 3x3
        if (pasoFase1 == 4 && rectJugador.overlaps(rectPortalMinijuegos)) {
            iniciarRompecabezasDeslizanteReal();
            return;
        }

        for (int i = proyectiles.size - 1; i >= 0; i--) {
            Proyectil p = proyectiles.get(i);
            p.bounds.x += p.vx * deltaTime;
            p.bounds.y += p.vy * deltaTime;

            if (p.bounds.x > LARGO_MUNDO || p.bounds.x < 0f) {
                proyectiles.removeIndex(i);
                continue;
            }

            if (p.esDelJugador) {
                if (pasoFase1 == 2 && vidaBoss > 0 && p.bounds.overlaps(rectBoss)) {
                    vidaBoss--;
                    flashGolpeBoss = 0.18f;
                    estrellasPuntos += 150;
                    crearDestellosArcoiris(p.bounds.x + 40f, p.bounds.y + 25f, 20, 280f);
                    reproducirSfx(3);
                    vibrarCorto(55);
                    proyectiles.removeIndex(i);

                    if (vidaBoss <= 0) {
                        pasoFase1 = 3;
                        estrellasPuntos += 500;
                        crearDestellosArcoiris(rectBoss.x + 120f, rectBoss.y + 110f, 45, 380f);
                    }
                    continue;
                }

                if (pasoFase1 == 3 && !tienePoniAliado && p.bounds.overlaps(rectJaulaPoni)) {
                    tienePoniAliado = true;
                    ponyAmigoX = rectJaulaPoni.x;
                    ponyAmigoY = rectJaulaPoni.y;
                    pasoFase1 = 4;
                    estrellasPuntos += 800;
                    reproducirSfx(6);
                    vibrarCorto(90);
                    crearDestellosArcoiris(rectJaulaPoni.x + 85f, rectJaulaPoni.y + 85f, 55, 420f);
                    proyectiles.removeIndex(i);
                    continue;
                }
            } else {
                if (p.bounds.overlaps(rectJugador)) {
                    proyectiles.removeIndex(i);
                    if (estaAgachado) {
                        crearDestellosArcoiris(posXPersonaje + ancho * 0.5f, posYPersonaje + 60f, 14, 200f);
                        reproducirSfx(2);
                    } else if (tiempoInvulnerable <= 0f) {
                        vidas--;
                        tiempoInvulnerable = 1.5f;
                        reproducirSfx(5);
                        vibrarCorto(90);
                        if (vidas <= 0) {
                            estadoActual = EstadoJuego.GAME_OVER;
                            reproducirSfx(7);
                            return;
                        }
                    }
                }
            }
        }

        if (tienePoniAliado) {
            float destinoPonyX = mirandoDerecha ? (posXPersonaje - 165f) : (posXPersonaje + ancho + 15f);
            ponyAmigoX += (destinoPonyX - ponyAmigoX) * 0.08f;
            ponyAmigoY += (posYPersonaje - ponyAmigoY) * 0.12f;
            ponyMiraDerecha = (posXPersonaje > ponyAmigoX);
        }

        boolean haySueloDebajo = false;
        float centroJugador = posXPersonaje + (ancho / 2f);

        for (int i = 0; i < plataformas.size; i++) {
            PlataformaNube nube = plataformas.get(i);
            Rectangle plataforma = nube.bounds;
            float parteSuperiorPlataforma = plataforma.y + plataforma.height;

            boolean estaDentroDelAncho = centroJugador >= plataforma.x && centroJugador <= plataforma.x + plataforma.width;
            boolean estaSobreLaPlataforma = Math.abs(posYPersonaje - parteSuperiorPlataforma) < 6f;

            if (estaDentroDelAncho && estaSobreLaPlataforma && !estaSaltando) {
                haySueloDebajo = true;
                posXPersonaje += nube.deltaXActual;
                break;
            }
        }

        if (posYPersonaje > SUELO_BASE_Y && !haySueloDebajo) {
            estaSaltando = true;
        }

        if (!estaSaltando) return;

        float posicionAnteriorY = posYPersonaje;
        velocidadY += GRAVEDAD * deltaTime;
        posYPersonaje += velocidadY * deltaTime;

        for (int i = 0; i < plataformas.size; i++) {
            Rectangle plataforma = plataformas.get(i).bounds;
            float parteSuperiorPlataforma = plataforma.y + plataforma.height;

            boolean coincideEnX = (posXPersonaje + ancho * 0.75f > plataforma.x)
                && (posXPersonaje + ancho * 0.25f < plataforma.x + plataforma.width);
            boolean estaCayendo = velocidadY <= 0;
            boolean estabaArriba = posicionAnteriorY >= parteSuperiorPlataforma - 5f;
            boolean ahoraEstaAbajo = posYPersonaje <= parteSuperiorPlataforma;

            if (coincideEnX && estaCayendo && estabaArriba && ahoraEstaAbajo) {
                posYPersonaje = parteSuperiorPlataforma;
                velocidadY = 0;
                estaSaltando = false;
                saltosRealizados = 0;
                jumpFrameIndex = 0;
                tiempoAnimacion = 0;
                if (personajeWalk[0] != null) personajeActual = personajeWalk[0];
                break;
            }
        }

        if (posYPersonaje < SUELO_BASE_Y) {
            posYPersonaje = SUELO_BASE_Y;
            velocidadY = 0;
            estaSaltando = false;
            saltosRealizados = 0;
            if (personajeWalk[0] != null) personajeActual = personajeWalk[0];
        }
    }

    private void updateAnimation(float deltaTime) {
        if (estaSaltando) {
            if (velocidadY > 220f) jumpFrameIndex = 0;
            else if (velocidadY > -220f) jumpFrameIndex = 1;
            else jumpFrameIndex = 2;

            if (personajeJump[jumpFrameIndex] != null) {
                personajeActual = personajeJump[jumpFrameIndex];
            }
        } else if (estaAgachado) {
            if (personajeCrouch[0] != null) {
                personajeActual = personajeCrouch[0];
            }
        } else if (seEstaMoviendo) {
            tiempoAnimacion += deltaTime;
            if (tiempoAnimacion >= tiempoEntreFrames) {
                tiempoAnimacion = 0;
                frameActual = (frameActual + 1) % personajeWalk.length;
                if (personajeWalk[frameActual] != null) {
                    personajeActual = personajeWalk[frameActual];
                }
            }
        }
    }

    @Override
    public void dispose() {
        juegoCerrado = true;
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (fontTitulo != null) fontTitulo.dispose();
        if (fontHUD != null) fontHUD.dispose();
        if (fontMision != null) fontMision.dispose();
        if (fondo != null) fondo.dispose();
        if (imagenPuzzleCompleta != null) imagenPuzzleCompleta.dispose();
        if (texturaNube != null) texturaNube.dispose();
        if (texturaEstrellaPoder != null) texturaEstrellaPoder.dispose();
        if (texPonyCaged != null) texPonyCaged.dispose();
        if (texPonyFree != null) texPonyFree.dispose();
        if (texShadowBoss != null) texShadowBoss.dispose();
        if (texMagicKey != null) texMagicKey.dispose();

        for (Texture t : personajeWalk) if (t != null) t.dispose();
        for (Texture t : personajeJump) if (t != null) t.dispose();
        for (Texture t : personajeCrouch) if (t != null) t.dispose();

        if (btnIzquierdaActivo != null) btnIzquierdaActivo.dispose();
        if (btnIzquierdaInactivo != null) btnIzquierdaInactivo.dispose();
        if (btnDerechaActivo != null) btnDerechaActivo.dispose();
        if (btnDerechaInactivo != null) btnDerechaInactivo.dispose();
        if (btnArribaActivo != null) btnArribaActivo.dispose();
        if (btnArribaInactivo != null) btnArribaInactivo.dispose();
        if (btnAbajoActivo != null) btnAbajoActivo.dispose();
        if (btnAbajoInactivo != null) btnAbajoInactivo.dispose();
        if (btnPoderActivo != null) btnPoderActivo.dispose();
        if (btnPoderInactivo != null) btnPoderInactivo.dispose();
    }
}
