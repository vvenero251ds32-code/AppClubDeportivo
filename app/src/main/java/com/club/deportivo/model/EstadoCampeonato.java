package com.club.deportivo.model;

import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.club.deportivo.R;

public enum EstadoCampeonato {
    EN_PLANIFICACION(R.string.est_campeonato_planificacion),
    EN_CURSO(R.string.est_campeonato_curso),
    FINALIZADO(R.string.est_campeonato_finalizado);

    @StringRes
    public final int etiqueta;

    EstadoCampeonato(@StringRes int etiqueta) {
        this.etiqueta = etiqueta;
    }

    @Nullable
    public static EstadoCampeonato desdeBd(@Nullable String valor) {
        if (valor == null) return null;
        for (EstadoCampeonato e : values()) {
            if (e.name().equals(valor)) return e;
        }
        return EN_PLANIFICACION;
    }
}
