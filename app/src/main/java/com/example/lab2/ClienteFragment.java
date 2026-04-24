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

import com.example.lab2.Activity.PersonaActivity;
import com.example.lab2.Adapter.AdapterPersona;
import com.example.lab2.Entitys.Persona;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ClienteFragment extends Fragment {

    private RecyclerView recyclerView;
    private AdapterPersona adapter;
    private List<Persona> listaPersonas;
    private FloatingActionButton btnAddPersona;
    private TextView tvEmpty;

    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler      = new Handler(Looper.getMainLooper());

    public ClienteFragment() { }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_cliente, container, false);

        recyclerView  = view.findViewById(R.id.rvPersonas);
        btnAddPersona = view.findViewById(R.id.btnAddPersona);
        tvEmpty       = view.findViewById(R.id.tvEmptyPersona);

        listaPersonas = new ArrayList<>();
        adapter = new AdapterPersona(requireContext(), listaPersonas);
        adapter.setOnListChanged(this::actualizarEstadoVacio);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        btnAddPersona.setOnClickListener(v ->
                startActivity(new Intent(requireActivity(), PersonaActivity.class)));

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarPersonas();
    }

    private void cargarPersonas() {
        executor.execute(() -> {
            List<Persona> resultado = db_prestamo
                    .getInstancia(requireContext())
                    .personaDAO()
                    .obtenerTodos();

            mainHandler.post(() -> {
                listaPersonas.clear();
                listaPersonas.addAll(resultado);
                adapter.notifyDataSetChanged();
                actualizarEstadoVacio();
            });
        });
    }

    private void actualizarEstadoVacio() {
        if (listaPersonas.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}