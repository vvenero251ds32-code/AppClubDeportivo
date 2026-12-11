package com.club.deportivo.ui.inscripcion;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.club.deportivo.R;
import com.club.deportivo.data.CampeonatoDao;
import com.club.deportivo.data.InscripcionEquipoDao;
import com.club.deportivo.databinding.DialogInscribirEquipoBinding;
import com.club.deportivo.databinding.FragmentInscripcionEquipoBinding;
import com.club.deportivo.model.Campeonato;
import com.club.deportivo.model.Equipo;
import com.club.deportivo.model.InscripcionEquipo;
import com.club.deportivo.util.AppExecutors;
import com.club.deportivo.util.SessionManager;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

public class InscripcionFragment extends Fragment {

    private FragmentInscripcionEquipoBinding b;
    private CampeonatoDao campeonatoDao;
    private InscripcionEquipoDao inscripcionDao;
    private SessionManager sesion;

    private final List<Campeonato> listaCampeonatos = new ArrayList<>();
    private Campeonato campeonatoSeleccionado;
    private InscripcionAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        b = FragmentInscripcionEquipoBinding.inflate(inflater, container, false);
        return b.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        campeonatoDao = new CampeonatoDao(requireContext());
        inscripcionDao = new InscripcionEquipoDao(requireContext());
        sesion = new SessionManager(requireContext());

        boolean puedeEditar = sesion.esAdmin() || sesion.esDelegado();
        adapter = new InscripcionAdapter(this::confirmarDesinscribir, puedeEditar);
        b.rvInscripciones.setAdapter(adapter);

        b.swipe.setOnRefreshListener(this::cargarInscripciones);
        b.fabInscribir.setVisibility(puedeEditar ? View.VISIBLE : View.GONE);
        b.fabInscribir.setOnClickListener(v -> mostrarDialogoInscribir());

        cargarCampeonatos();
    }

    private void cargarCampeonatos() {
        AppExecutors.ejecutar(this, () -> campeonatoDao.listar(), lista -> {
            listaCampeonatos.clear();
            if (lista != null) listaCampeonatos.addAll(lista);

            if (listaCampeonatos.isEmpty()) {
                b.tvInfoCampeonato.setText(R.string.camp_vacio);
                b.tvVacio.setVisibility(View.VISIBLE);
                b.fabInscribir.setEnabled(false);
                return;
            }

            List<String> nombres = new ArrayList<>();
            for (Campeonato c : listaCampeonatos) {
                nombres.add(c.tituloCompleto());
            }

            ArrayAdapter<String> adapterSpinner = new ArrayAdapter<>(
                    requireContext(), android.R.layout.simple_dropdown_item_1line, nombres);
            b.actvCampeonato.setAdapter(adapterSpinner);

            b.actvCampeonato.setOnItemClickListener((parent, v, position, id) -> {
                campeonatoSeleccionado = listaCampeonatos.get(position);
                actualizarInfoCampeonato();
                cargarInscripciones();
            });

            // Selecciona el primer campeonato por defecto
            campeonatoSeleccionado = listaCampeonatos.get(0);
            b.actvCampeonato.setText(campeonatoSeleccionado.tituloCompleto(), false);
            actualizarInfoCampeonato();
            cargarInscripciones();
        }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void actualizarInfoCampeonato() {
        if (campeonatoSeleccionado == null) return;
        String info = "Inicio: " + campeonatoSeleccionado.fechaInicio +
                " | Fin: " + campeonatoSeleccionado.fechaFin +
                " | Estado: " + getString(campeonatoSeleccionado.estado.etiqueta);
        b.tvInfoCampeonato.setText(info);
    }

    private void cargarInscripciones() {
        if (campeonatoSeleccionado == null) {
            b.swipe.setRefreshing(false);
            return;
        }
        b.swipe.setRefreshing(true);
        AppExecutors.ejecutar(this,
                () -> inscripcionDao.listarPorCampeonato(campeonatoSeleccionado.idCampeonato),
                lista -> {
                    b.swipe.setRefreshing(false);
                    adapter.setLista(lista);
                    boolean vacio = lista == null || lista.isEmpty();
                    b.tvVacio.setVisibility(vacio ? View.VISIBLE : View.GONE);
                },
                e -> {
                    b.swipe.setRefreshing(false);
                    Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show();
                });
    }

    private void mostrarDialogoInscribir() {
        if (campeonatoSeleccionado == null) return;

        AppExecutors.ejecutar(this,
                () -> inscripcionDao.listarEquiposDisponibles(campeonatoSeleccionado.idCampeonato),
                disponibles -> {
                    if (disponibles == null || disponibles.isEmpty()) {
                        Toast.makeText(requireContext(), "No hay equipos disponibles para inscribir", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DialogInscribirEquipoBinding db = DialogInscribirEquipoBinding.inflate(getLayoutInflater());
                    List<String> nombresEquipos = new ArrayList<>();
                    for (Equipo eq : disponibles) {
                        nombresEquipos.add(eq.nombre);
                    }

                    ArrayAdapter<String> eqAdapter = new ArrayAdapter<>(
                            requireContext(), android.R.layout.simple_dropdown_item_1line, nombresEquipos);
                    db.actvEquipo.setAdapter(eqAdapter);

                    final Equipo[] equipoSeleccionado = {null};

                    db.actvEquipo.setOnItemClickListener((parent, view, position, id) -> {
                        equipoSeleccionado[0] = disponibles.get(position);
                        String del = equipoSeleccionado[0].nombreDelegado != null ?
                                equipoSeleccionado[0].nombreDelegado : equipoSeleccionado[0].dniDelegado;
                        db.tvDetalleEquipo.setText("Delegado: " + (del != null ? del : "S/D"));
                    });

                    new MaterialAlertDialogBuilder(requireContext())
                            .setView(db.getRoot())
                            .setPositiveButton(R.string.btn_inscribir, (dialog, which) -> {
                                if (equipoSeleccionado[0] == null) {
                                    Toast.makeText(requireContext(), "Selecciona un equipo", Toast.LENGTH_SHORT).show();
                                    return;
                                }
                                registrarInscripcion(equipoSeleccionado[0]);
                            })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void registrarInscripcion(Equipo eq) {
        long usuarioId = sesion.getUsuarioId();
        AppExecutors.ejecutar(this,
                () -> inscripcionDao.inscribir(campeonatoSeleccionado.idCampeonato, eq.idEquipo, usuarioId),
                id -> {
                    Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                    cargarInscripciones();
                },
                e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
    }

    private void confirmarDesinscribir(InscripcionEquipo ie) {
        String mensaje = getString(R.string.confirmar_desinscribir, ie.equipoNombre, ie.campeonatoNombre);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.btn_desinscribir)
                .setMessage(mensaje)
                .setPositiveButton(R.string.btn_desinscribir, (dialog, which) -> {
                    AppExecutors.ejecutar(this, () -> {
                        inscripcionDao.desinscribir(ie.idCampeonato, ie.idEquipo);
                        return true;
                    }, ok -> {
                        Toast.makeText(requireContext(), R.string.guardado_ok, Toast.LENGTH_SHORT).show();
                        cargarInscripciones();
                    }, e -> Toast.makeText(requireContext(), R.string.error_generico, Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        b = null;
    }
}
