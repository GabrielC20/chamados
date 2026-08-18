package facemp.edu.br.chamados;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;


public class ChamadoAdapter extends RecyclerView.Adapter<ChamadoAdapter.ChamadoViewHolder> {

    private List<Chamado> chamados;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEditClick(Chamado chamado);
        void onDeleteClick(Chamado chamado);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ChamadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chamado, parent, false);
        return new ChamadoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChamadoViewHolder holder, int position) {
        Chamado chamado = chamados.get(position);

        // Configurar cores baseadas no status
        boolean isPendente = !chamado.isConcluido();
        
        // Cor de fundo do card - Pendentes têm tom amarelado/laranja claro
        if (isPendente) {
            holder.cardChamado.setCardBackgroundColor(Color.parseColor("#3D2817")); // Tom amarelado escuro
            holder.cardChamado.setStrokeColor(Color.parseColor("#FF9800")); // Borda laranja
            holder.cardChamado.setStrokeWidth(2);
        } else {
            holder.cardChamado.setCardBackgroundColor(Color.parseColor("#1E1E1E")); // Cor padrão escura
            holder.cardChamado.setStrokeColor(Color.parseColor("#2A2A2A")); // Borda padrão
            holder.cardChamado.setStrokeWidth(1);
        }

        holder.textDescricao.setText(chamado.getDescricao());

        holder.textHoraInicio.setText("🕐 Início: " +
                (chamado.getHoraInicio() != null ? dateFormat.format(chamado.getHoraInicio()) : "N/A"));

        holder.textHoraFim.setText("🏁 Fim: " +
                (chamado.getHoraFim() != null ? dateFormat.format(chamado.getHoraFim()) : "N/A"));

        String empresaNome = chamado.getEmpresaNome();
        if (empresaNome != null && !empresaNome.isEmpty()) {
            holder.textEmpresa.setText("🏢 " + empresaNome);
            holder.textEmpresa.setVisibility(View.VISIBLE);
        } else {
            holder.textEmpresa.setVisibility(View.GONE);
        }

        // Status com cor dinâmica
        if (isPendente) {
            holder.textConcluido.setText("⚠️ PENDENTE");
            holder.textConcluido.setBackgroundColor(Color.parseColor("#FF9800")); // Laranja
            holder.textConcluido.setTextColor(Color.parseColor("#000000"));
        } else {
            holder.textConcluido.setText("✅ CONCLUÍDO");
            holder.textConcluido.setBackgroundColor(Color.parseColor("#4CAF50")); // Verde
            holder.textConcluido.setTextColor(Color.parseColor("#FFFFFF"));
        }


        Double lat = chamado.getLatitude();
        Double lon = chamado.getLongitude();

        if (lat != null && lon != null && lat != 0 && lon != 0) {
            String endereco = LocalizacaoUtil.getEndereco(
                    holder.itemView.getContext(),
                    chamado.getLatitude(),
                    chamado.getLongitude());

            holder.textLocalizacao.setText("📍 " + endereco);
            holder.textLocalizacao.setVisibility(View.VISIBLE);
        } else {
            holder.textLocalizacao.setText("📍 Sem localização");
            holder.textLocalizacao.setVisibility(View.VISIBLE);
        }



        holder.btnEditar.setOnClickListener(v -> {
            if (listener != null) listener.onEditClick(chamado);
        });

        holder.btnExcluir.setOnClickListener(v -> {
            if (listener != null) listener.onDeleteClick(chamado);
        });
    }

    @Override
    public int getItemCount() {
        return chamados != null ? chamados.size() : 0;
    }

    public void setChamados(List<Chamado> chamados) {
        this.chamados = chamados;
        notifyDataSetChanged();
    }

    static class ChamadoViewHolder extends RecyclerView.ViewHolder {

        MaterialCardView cardChamado;
        TextView textDescricao, textHoraInicio, textHoraFim,
                textEmpresa, textConcluido, textLocalizacao;

        Button btnEditar, btnExcluir;

        public ChamadoViewHolder(@NonNull View itemView) {
            super(itemView);

            cardChamado = itemView.findViewById(R.id.card_chamado);
            textDescricao = itemView.findViewById(R.id.text_descricao);
            textHoraInicio = itemView.findViewById(R.id.text_hora_inicio);
            textHoraFim = itemView.findViewById(R.id.text_hora_fim);
            textEmpresa = itemView.findViewById(R.id.text_empresa);
            textConcluido = itemView.findViewById(R.id.text_concluido);
            textLocalizacao = itemView.findViewById(R.id.text_localizacao);
            btnEditar = itemView.findViewById(R.id.btn_editar);
            btnExcluir = itemView.findViewById(R.id.btn_excluir);
        }
    }

}
