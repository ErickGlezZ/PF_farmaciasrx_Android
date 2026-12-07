package com.example.farmaciasrx.ui.pacientes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Paciente;

import java.util.ArrayList;
import java.util.List;

public class PacienteAdapter
        extends RecyclerView.Adapter<PacienteAdapter.PacienteViewHolder> {

    public interface OnPacienteActionListener {
        void onVer(Paciente paciente);
        void onEditar(Paciente paciente);
        void onEliminar(Paciente paciente);
    }

    private final List<Paciente> listaPacientes = new ArrayList<>();
    private final OnPacienteActionListener listener;

    public PacienteAdapter(OnPacienteActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public PacienteViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_paciente, parent, false);

        return new PacienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull PacienteViewHolder holder,
            int position
    ) {
        Paciente paciente = listaPacientes.get(position);

        holder.txtNombre.setText(paciente.getNombreCompleto());
        holder.txtSsn.setText("SSN: " + paciente.getSsn());
        holder.txtEdad.setText("Edad: " + paciente.getEdad() + " años");

        holder.txtDireccion.setText(
                paciente.getCalle() + " " +
                        paciente.getNumero() + ", " +
                        paciente.getColonia()
        );

        holder.btnVer.setOnClickListener(v ->
                listener.onVer(paciente)
        );

        holder.btnEditar.setOnClickListener(v ->
                listener.onEditar(paciente)
        );

        holder.btnEliminar.setOnClickListener(v ->
                listener.onEliminar(paciente)
        );
    }

    @Override
    public int getItemCount() {
        return listaPacientes.size();
    }

    public void actualizarLista(List<Paciente> nuevaLista) {
        listaPacientes.clear();

        if (nuevaLista != null) {
            listaPacientes.addAll(nuevaLista);
        }

        notifyDataSetChanged();
    }

    static class PacienteViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombre;
        TextView txtSsn;
        TextView txtEdad;
        TextView txtDireccion;

        Button btnVer;
        Button btnEditar;
        Button btnEliminar;

        public PacienteViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombre = itemView.findViewById(R.id.txtNombrePaciente);
            txtSsn = itemView.findViewById(R.id.txtSsnPaciente);
            txtEdad = itemView.findViewById(R.id.txtEdadPaciente);
            txtDireccion = itemView.findViewById(R.id.txtDireccionPaciente);

            btnVer = itemView.findViewById(R.id.btnVerPaciente);
            btnEditar = itemView.findViewById(R.id.btnEditarPaciente);
            btnEliminar = itemView.findViewById(R.id.btnEliminarPaciente);
        }
    }
}
