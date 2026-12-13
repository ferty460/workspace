package com.example.workspace.media_library.calculator;

import com.example.workspace.media_library.model.progress.MediaProgress;

public interface ProgressCalculator<T extends MediaProgress> {

    double calculate(T progress);
    Class<T> getSupportedType();

}
