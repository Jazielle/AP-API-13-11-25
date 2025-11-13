package com.calabozosydragones;

import retrofit2.Call;
import retrofit2.http.GET;

public interface Open5eApi {
    // Nueva URL de la lista de personajes
    @GET("character")
    Call<MonsterResponse> getMonsters();
}