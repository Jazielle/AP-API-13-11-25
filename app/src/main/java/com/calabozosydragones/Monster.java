package com.calabozosydragones;

import com.google.gson.annotations.SerializedName;

public class Monster {
    @SerializedName("name")
    public String name;

    // Cambiamos hit_points por species (Humano, Alien, etc.)
    @SerializedName("species")
    public String species;
}