package com.satyam.chiknichameli;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;
import android.graphics.drawable.AnimationDrawable;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextToSpeech tts;
    private SpeechRecognizer speechRecognizer;
    private ImageView avatar;
    private RelativeLayout backgroundLayout;
    private final int PERMISSION_REQUEST_CODE = 1;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        avatar = findViewById(R.id.avatarImage);
        backgroundLayout = findViewById(R.id.backgroundLayout);

        startBackgroundAnimation();
        requestPermissions();

        tts = new TextToSpeech(this, status -> {
            if(status == TextToSpeech.SUCCESS){
                tts.setLanguage(Locale.ENGLISH);
                speakIntro();
            }
        });

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override public void onReadyForSpeech(Bundle params) {}
            @Override public void onBeginningOfSpeech() {}
            @Override public void onRmsChanged(float rmsdB) {}
            @Override public void onBufferReceived(byte[] buffer) {}
            @Override public void onEndOfSpeech() {}
            @Override public void onError(int error) {}
            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if(matches != null && !matches.isEmpty()){
                    handleCommand(matches.get(0).toLowerCase());
                }
            }
            @Override public void onPartialResults(Bundle partialResults) {}
            @Override public void onEvent(int eventType, Bundle params) {}
        });

        startListening();
    }

    private void startBackgroundAnimation() {
        AnimationDrawable animation = (AnimationDrawable) backgroundLayout.getBackground();
        animation.setEnterFadeDuration(100);
        animation.setExitFadeDuration(100);
        animation.start();
    }

    private void requestPermissions() {
        String[] permissions = {Manifest.permission.RECORD_AUDIO, Manifest.permission.CALL_PHONE};
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.M){
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    private void speakIntro() {
        tts.speak("Hi Satyam! I am Chikni Chameli, developed by Satyam Tripathi.", TextToSpeech.QUEUE_FLUSH, null, "introID");
    }

    private void startListening() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.ENGLISH);
        speechRecognizer.startListening(intent);
    }

    private void handleCommand(String command) {
        try {
            if(command.contains("time")){
                String time = java.text.DateFormat.getTimeInstance().format(new java.util.Date());
                tts.speak("Current time is " + time, TextToSpeech.QUEUE_FLUSH, null, "timeID");
            } else if(command.contains("date")){
                String date = java.text.DateFormat.getDateInstance().format(new java.util.Date());
                tts.speak("Today is " + date, TextToSpeech.QUEUE_FLUSH, null, "dateID");
            } else if(command.contains("open whatsapp")){
                Intent i = getPackageManager().getLaunchIntentForPackage("com.whatsapp");
                if(i != null) startActivity(i);
            } else if(command.contains("call")){
                Intent i = new Intent(Intent.ACTION_CALL, Uri.parse("tel:1234567890"));
                if(ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED)
                    startActivity(i);
            } else if(command.contains("flashlight on")){
                tts.speak("Flashlight function not implemented yet", TextToSpeech.QUEUE_FLUSH, null, "flashID");
            } else if(command.contains("play music")){
                tts.speak("Music function not implemented yet", TextToSpeech.QUEUE_FLUSH, null, "musicID");
            } else {
                tts.speak("I did not understand the command.", TextToSpeech.QUEUE_FLUSH, null, "unknownID");
            }
        } catch(Exception e){
            e.printStackTrace();
        }
        startListening(); // Continuous listening
    }

    @Override
    protected void onDestroy() {
        if(tts != null) { tts.stop(); tts.shutdown(); }
        if(speechRecognizer != null) { speechRecognizer.destroy(); }
        super.onDestroy();
    }
}