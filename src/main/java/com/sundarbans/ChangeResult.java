package com.sundarbans;

public record ChangeResult(double forestBeforeHa, double forestAfterHa,
                           double lossHa, double gainHa) {
    @Override
    public String toString() {
        return String.format("Forest before: %.0f ha%nForest after: %.0f ha%nLoss: %.1f ha%nGain: %.1f ha", forestBeforeHa, forestAfterHa, lossHa, gainHa);

    }
}