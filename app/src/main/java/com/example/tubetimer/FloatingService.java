package com.example.tubetimer;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.media.AudioManager;
import android.os.Build;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;

public class FloatingService extends Service {
    private WindowManager windowManager;
    private WindowManager.LayoutParams params;
    private View engrenagemView;
    private LinearLayout menuOpcoes;

    private View lixeiraView;
    private ImageView iconeLixeira;
    private WindowManager.LayoutParams lixeiraParams;

    private int initialX, initialY;
    private float initialTouchX, initialTouchY;
    private boolean isDragging = false;
    private long touchStartTime = 0;

    // Variáveis da Transparência (Efeito Fantasma)
    private Handler inatividadeHandler = new Handler(Looper.getMainLooper());
    private Runnable fadeRunnable = () -> {
        if (engrenagemView != null) engrenagemView.setAlpha(0.3f); // Fica 70% transparente
    };

    private TextView t15, t30, t45, tCancel;
    private CountDownTimer temporizador;
    private NotificationManager notificationManager;
    private static final String CANAL_ID = "TUBE_TIMER_CANAL";

    @Override
    public IBinder onBind(Intent intent) { return null; }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && "ACAO_CANCELAR_TIMER".equals(intent.getAction())) {
            cancelarTimer();
        }
        return START_STICKY;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        notificationManager = getSystemService(NotificationManager.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(CANAL_ID, "Timer do YouTube", NotificationManager.IMPORTANCE_LOW);
            notificationManager.createNotificationChannel(canal);
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        // --- LIXEIRA ---
        lixeiraView = LayoutInflater.from(this).inflate(R.layout.layout_lixeira, null);
        iconeLixeira = lixeiraView.findViewById(R.id.icone_lixeira);
        iconeLixeira.setAlpha(0.6f);

        lixeiraParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                PixelFormat.TRANSLUCENT
        );

        // --- ENGRENAGEM E MENU ---
        engrenagemView = LayoutInflater.from(this).inflate(R.layout.layout_engrenagem, null);
        menuOpcoes = engrenagemView.findViewById(R.id.menu_opcoes);
        t15 = engrenagemView.findViewById(R.id.text_15);
        t30 = engrenagemView.findViewById(R.id.text_30);
        t45 = engrenagemView.findViewById(R.id.text_45);
        tCancel = engrenagemView.findViewById(R.id.text_cancel);

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT, WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0; params.y = 200;
        windowManager.addView(engrenagemView, params);

        t15.setOnClickListener(v -> { iniciarContagem(15); toggleMenu(); });
        t30.setOnClickListener(v -> { iniciarContagem(30); toggleMenu(); });
        t45.setOnClickListener(v -> { iniciarContagem(45); toggleMenu(); });
        tCancel.setOnClickListener(v -> { cancelarTimer(); toggleMenu(); });

        View iconeEngrenagem = engrenagemView.findViewById(R.id.icone_engrenagem);

        iconeEngrenagem.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        resetarInatividade(); // Restaura a cor 100% ao tocar
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        isDragging = false;
                        touchStartTime = System.currentTimeMillis();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        resetarInatividade(); // Mantém visível enquanto arrasta
                        float diffX = event.getRawX() - initialTouchX;
                        float diffY = event.getRawY() - initialTouchY;

                        if (!isDragging && Math.sqrt(diffX * diffX + diffY * diffY) > 15 && menuOpcoes.getVisibility() == View.GONE) {
                            isDragging = true;
                            if (lixeiraView.getParent() == null) windowManager.addView(lixeiraView, lixeiraParams);
                        }

                        if (isDragging) {
                            params.x = initialX + (int) diffX;
                            params.y = initialY + (int) diffY;
                            windowManager.updateViewLayout(engrenagemView, params);

                            // CORREÇÃO DA HORIZONTAL: Pega a altura da tela no momento exato do arrasto
                            int telaAlturaAtual = getResources().getDisplayMetrics().heightPixels;

                            if (event.getRawY() > telaAlturaAtual - 350) {
                                iconeLixeira.setScaleX(1.3f);
                                iconeLixeira.setScaleY(1.3f);
                                iconeLixeira.setAlpha(1.0f);
                            } else {
                                iconeLixeira.setScaleX(1.0f);
                                iconeLixeira.setScaleY(1.0f);
                                iconeLixeira.setAlpha(0.6f);
                            }
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        resetarInatividade(); // Inicia a contagem de 4 seg pra sumir
                        long tempoTotal = System.currentTimeMillis() - touchStartTime;

                        int telaAlturaSoltou = getResources().getDisplayMetrics().heightPixels;

                        if (lixeiraView.getParent() != null) windowManager.removeView(lixeiraView);

                        if (!isDragging && tempoTotal < 200) {
                            toggleMenu();
                        } else if (isDragging) {
                            if (event.getRawY() > telaAlturaSoltou - 350) {
                                fecharApp();
                            }
                        }

                        iconeLixeira.setScaleX(1.0f);
                        iconeLixeira.setScaleY(1.0f);
                        iconeLixeira.setAlpha(0.6f);
                        isDragging = false;
                        return true;
                }
                return false;
            }
        });

        // Chama a transparência pela primeira vez ao iniciar o app
        resetarInatividade();
    }

    private void resetarInatividade() {
        engrenagemView.setAlpha(1.0f); // Fica 100% visível
        inatividadeHandler.removeCallbacks(fadeRunnable); // Cancela timers antigos

        // Só fica transparente se o menu estiver FECHADO
        if (menuOpcoes.getVisibility() == View.GONE) {
            inatividadeHandler.postDelayed(fadeRunnable, 4000); // 4 segundos pra ficar transparente
        }
    }

    private void toggleMenu() {
        if (menuOpcoes.getVisibility() == View.GONE) {
            menuOpcoes.setVisibility(View.VISIBLE);
        } else {
            menuOpcoes.setVisibility(View.GONE);
        }
        resetarInatividade(); // Atualiza a lógica da transparência quando abre/fecha
    }

    private void iniciarContagem(int minutos) {
        cancelarTimer();
        Toast.makeText(this, "Timer de " + minutos + "m ativado!", Toast.LENGTH_SHORT).show();

        Intent intentCancelar = new Intent(this, FloatingService.class);
        intentCancelar.setAction("ACAO_CANCELAR_TIMER");
        android.app.PendingIntent pIntentCancelar = android.app.PendingIntent.getService(
                this, 0, intentCancelar,
                android.app.PendingIntent.FLAG_UPDATE_CURRENT | android.app.PendingIntent.FLAG_IMMUTABLE
        );

        long tempoMilis = 5000L; // <-- ESTÁ EM 5 SEGUNDOS PARA TESTE RÁPIDO
         //long tempoMilis = minutos * 60 * 1000L;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CANAL_ID)
                .setSmallIcon(android.R.drawable.ic_media_pause)
                .setContentTitle("YouTube suspenso em breve")
                .setOngoing(true)
                .setUsesChronometer(true)
                .setChronometerCountDown(true)
                .setWhen(System.currentTimeMillis() + tempoMilis)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancelar", pIntentCancelar);

        notificationManager.notify(1, builder.build());

        temporizador = new CountDownTimer(tempoMilis, tempoMilis) {
            @Override
            public void onTick(long millisUntilFinished) {}

            @Override
            public void onFinish() {
                notificationManager.cancel(1);
                pausarMediaDoSistema();
            }
        }.start();
    }

    private void cancelarTimer() {
        if (temporizador != null) {
            temporizador.cancel();
            notificationManager.cancel(1);
            Toast.makeText(this, "Timer Cancelado", Toast.LENGTH_SHORT).show();
            temporizador = null;
        }
    }

    private void pausarMediaDoSistema() {
        AudioManager audioManager = (AudioManager) getSystemService(AUDIO_SERVICE);
        if (audioManager != null) {
            audioManager.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE));
            audioManager.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE));
        }
    }

    private void fecharApp() {
        cancelarTimer();
        inatividadeHandler.removeCallbacks(fadeRunnable);
        Toast.makeText(this, "TubeTimer Fechado", Toast.LENGTH_SHORT).show();
        stopSelf();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        cancelarTimer();
        inatividadeHandler.removeCallbacks(fadeRunnable);
        if (lixeiraView != null && lixeiraView.getParent() != null) windowManager.removeView(lixeiraView);
        if (engrenagemView != null) windowManager.removeView(engrenagemView);
    }
}