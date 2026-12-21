package com.newyears;

import net.fabricmc.api.ClientModInitializer;

public class NewYearsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("New Years Client loaded!");
    }
}
