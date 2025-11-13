package com.calabozosydragones;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class MonsterResponse {

    @SerializedName("count")
    public int count;

    @SerializedName("results")
    public List<Monster> results;
}