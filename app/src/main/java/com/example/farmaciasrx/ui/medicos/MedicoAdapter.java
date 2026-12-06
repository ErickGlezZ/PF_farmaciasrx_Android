package com.example.farmaciasrx.ui.medicos;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;

import com.example.farmaciasrx.R;
import com.example.farmaciasrx.model.Medico;

import java.util.ArrayList;
import java.util.List;

public class MedicoAdapter
        extends RecyclerView.Adapter<MedicoAdapter.MedicoViewHolder> {

    private List<Medico> listaMedicos = new ArrayList<>();

    private final OnMedicoActionListener listener;

    public interface OnMedicoActionListener {

        void onVer(Medico medico);

        void onEditar(Medico medico);

        void onEliminar(Medico medico);
    }

    public MedicoAdapter(OnMedicoActionListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedicoViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType) {

        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medico, parent, false);

        return new MedicoViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(
            @NonNull MedicoViewHolder holder,
            int position) {

        Medico medico = listaMedicos.get(position);

        holder.txtNombreMedico.setText(
                medico.getNombre() + " "
                        + medico.getPrimerAp() + " "
                        + medico.getSegundoApe()
        );

        holder.txtEspecialidad.setText(
                medico.getEspecialidad()
        );

        holder.txtSsn.setText(
                "SSN: " + medico.getSsn()
        );

        holder.txtExperiencia.setText(
                "Experiencia: "
                        + medico.getAniosExperiencia()
                        + " años"
        );

        holder.btnVer.setOnClickListener(v -> {
            if (listener != null) {
                listener.onVer(medico);
            }
        });

        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditar(medico);
            }
        });

        holder.btnEliminar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEliminar(medico);
            }
        });
    }

    @Override
    public int getItemCount() {
        return listaMedicos.size();
    }

    public void actualizarLista(List<Medico> nuevaLista) {

        List<Medico> nuevaCopia = new ArrayList<>(nuevaLista);

        DiffUtil.DiffResult resultado = DiffUtil.calculateDiff(
                new DiffUtil.Callback() {

                    @Override
                    public int getOldListSize() {
                        return listaMedicos.size();
                    }

                    @Override
                    public int getNewListSize() {
                        return nuevaCopia.size();
                    }

                    @Override
                    public boolean areItemsTheSame(
                            int oldItemPosition,
                            int newItemPosition) {

                        return listaMedicos.get(oldItemPosition)
                                .getIdMedico()
                                == nuevaCopia.get(newItemPosition)
                                .getIdMedico();
                    }

                    @Override
                    public boolean areContentsTheSame(
                            int oldItemPosition,
                            int newItemPosition) {

                        Medico anterior =
                                listaMedicos.get(oldItemPosition);

                        Medico nuevo =
                                nuevaCopia.get(newItemPosition);

                        return anterior.getSsn().equals(nuevo.getSsn())
                                && anterior.getNombre().equals(nuevo.getNombre())
                                && anterior.getPrimerAp().equals(nuevo.getPrimerAp())
                                && anterior.getSegundoApe().equals(nuevo.getSegundoApe())
                                && anterior.getEspecialidad().equals(nuevo.getEspecialidad())
                                && anterior.getAniosExperiencia()
                                == nuevo.getAniosExperiencia();
                    }
                }
        );

        listaMedicos = nuevaCopia;
        resultado.dispatchUpdatesTo(this);
    }

    static class MedicoViewHolder extends RecyclerView.ViewHolder {

        TextView txtNombreMedico;
        TextView txtEspecialidad;
        TextView txtSsn;
        TextView txtExperiencia;

        Button btnVer;
        Button btnEditar;
        Button btnEliminar;

        public MedicoViewHolder(@NonNull View itemView) {
            super(itemView);

            txtNombreMedico =
                    itemView.findViewById(R.id.txtNombreMedico);

            txtEspecialidad =
                    itemView.findViewById(R.id.txtEspecialidad);

            txtSsn =
                    itemView.findViewById(R.id.txtSsn);

            txtExperiencia =
                    itemView.findViewById(R.id.txtExperiencia);

            btnVer =
                    itemView.findViewById(R.id.btnVerMedico);

            btnEditar =
                    itemView.findViewById(R.id.btnEditarMedico);

            btnEliminar =
                    itemView.findViewById(R.id.btnEliminarMedico);
        }
    }
}
