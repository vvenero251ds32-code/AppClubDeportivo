package com.club.deportivo.model;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.club.deportivo.R;

public enum EstadoEquipo {
    ACTIVO(R.string.estado_activo),
    INACTIVO(R.string.estado_inactivo);

    @StringRes
    public final int etiqueta;

    EstadoEquipo(@StringRes int etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Nullable
    public static EstadoEquipo desdeBd(@Nullable String valor) {
        if (valor == null) return null;
        for (EstadoEquipo e : values()) {
            if (e.name().equals(valor)) return e;
        }
        return ACTIVO;
    }
}
