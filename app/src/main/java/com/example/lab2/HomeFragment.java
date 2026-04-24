package com.example.lab2;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.lab2.Activity.PrestamoActivity;
import com.example.lab2.Adapter.AdapterPrestamo;
import com.example.lab2.Model.PrestamoConDetalle;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdapterPrestamo adapter;
    private List<PrestamoConDetalle> listaPrestamos;
    private FloatingActionButton btnAddPrestamo;
    private TextView tvEmpty;
    private TabLayout tabLayout;

    private boolean mostrandoActivos = true;  // tab inicial = Activos

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler      = new Handler(Looper.getMainLooper());

    public HomeFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        recyclerView   = view.findViewById(R.id.rvPrestamos);
        btnAddPrestamo = view.findViewById(R.id.btnAddPrestamo);
        tvEmpty        = view.findViewById(R.id.tvEmptyPrestamo);
        tabLayout      = view.findViewById(R.id.tabsPrestamo);

        // Crear tabs
        tabLayout.addTab(tabLayout.newTab().setText("Activos"));
        tabLayout.addTab(tabLayout.newTab().setText("Historial"));

        listaPrestamos = new ArrayList<>();
        adapter = new AdapterPrestamo(requireContext(), listaPrestamos, false);
        adapter.setOnListChanged(this::actualizarEstadoVacio);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        // Cambio de tab
        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                mostrandoActivos = (tab.getPosition() == 0);
                // Recrear adapter con modo correcto
                adapter = new AdapterPrestamo(requireContext(), listaPrestamos, !mostrandoActivos);
                adapter.setOnListChanged(HomeFragment.this::actualizarEstadoVacio);
                recyclerView.setAdapter(adapter);
                tvEmpty.setText(mostrandoActivos
                        ? "No hay préstamos activos"
                        : "No hay préstamos en el historial");
                cargarPrestamos();
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) { }
            @Override public void onTabReselected(TabLayout.Tab tab) { }
        });

        btnAddPrestamo.setOnClickListener(v ->
                startActivity(new Intent(requireActivity(), PrestamoActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarPrestamos();
    }

    private void cargarPrestamos() {
        executor.execute(() -> {
            List<PrestamoConDetalle> resultado = mostrandoActivos
                    ? db_prestamo.getInstancia(requireContext()).prestamoDAO().obtenerActivos()
                    : db_prestamo.getInstancia(requireContext()).prestamoDAO().obtenerHistorial();

            mainHandler.post(() -> {
                listaPrestamos.clear();
                listaPrestamos.addAll(resultado);
                adapter.notifyDataSetChanged();
                actualizarEstadoVacio();
            });
        });
    }

    private void actualizarEstadoVacio() {
        if (listaPrestamos.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}