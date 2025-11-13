package com.calabozosydragones;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

import java.security.cert.X509Certificate;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        final TextView textoPantalla = findViewById(R.id.tvResultados);
        textoPantalla.setText("Conectando con Rick y Morty...");

        try {
            // 1. Configuración de Retrofit (Con la URL de Rick y Morty)
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("https://rickandmortyapi.com/api/") // URL NUEVA
                    .client(getUnsafeOkHttpClient()) // Mantenemos el "Hack" por seguridad
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            // 2. Crear servicio
            Open5eApi service = retrofit.create(Open5eApi.class);

            // 3. Llamar a la API
            Call<MonsterResponse> call = service.getMonsters();

            call.enqueue(new Callback<MonsterResponse>() {
                @Override
                public void onResponse(Call<MonsterResponse> call, Response<MonsterResponse> response) {
                    if (response.isSuccessful()) {
                        MonsterResponse respuesta = response.body();
                        textoPantalla.setText(""); // Limpiamos mensaje de carga

                        if (respuesta != null && respuesta.results != null) {
                            // Bucle para mostrar cada personaje
                            for (Monster personaje : respuesta.results) {
                                // AQUÍ SÍ EXISTE LA VARIABLE 'personaje'
                                textoPantalla.append("• " + personaje.name + " (" + personaje.species + ")\n\n");
                            }
                        } else {
                            textoPantalla.setText("La lista llegó vacía.");
                        }
                    } else {
                        textoPantalla.setText("ERROR DEL SERVIDOR: " + response.code());
                    }
                }

                @Override
                public void onFailure(Call<MonsterResponse> call, Throwable t) {
                    // AQUÍ NO EXISTE EL MONSTRUO, SOLO EL ERROR
                    textoPantalla.setText("FALLÓ LA CONEXIÓN:\n" + t.getMessage());
                    t.printStackTrace();
                }
            });

        } catch (Exception e) {
            textoPantalla.setText("ERROR AL INICIAR:\n" + e.getMessage());
        }
    }

    // --- CÓDIGO DEL HACK DE SEGURIDAD (User-Agent + SSL) ---
    private static okhttp3.OkHttpClient getUnsafeOkHttpClient() {
        try {
            final TrustManager[] trustAllCerts = new TrustManager[] {
                    new X509TrustManager() {
                        @Override
                        public void checkClientTrusted(X509Certificate[] chain, String authType) {}
                        @Override
                        public void checkServerTrusted(X509Certificate[] chain, String authType) {}
                        @Override
                        public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[]{}; }
                    }
            };

            final SSLContext sslContext = SSLContext.getInstance("SSL");
            sslContext.init(null, trustAllCerts, new java.security.SecureRandom());
            final javax.net.ssl.SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

            okhttp3.OkHttpClient.Builder builder = new okhttp3.OkHttpClient.Builder();
            builder.sslSocketFactory(sslSocketFactory, (X509TrustManager)trustAllCerts[0]);
            builder.hostnameVerifier((hostname, session) -> true);

            // El disfraz de navegador (User-Agent)
            builder.addInterceptor(chain -> {
                okhttp3.Request original = chain.request();
                okhttp3.Request request = original.newBuilder()
                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36")
                        .build();
                return chain.proceed(request);
            });

            return builder.build();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}