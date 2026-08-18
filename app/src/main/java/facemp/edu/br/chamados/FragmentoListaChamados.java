package facemp.edu.br.chamados;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class FragmentoListaChamados extends Fragment implements ChamadoAdapter.OnItemClickListener {

    private RecyclerView recyclerView;
    private ChamadoAdapter adapter;
    private ChamadoViewModel viewModel;
    private EditText editPesquisar;
    private TextView textFiltrosAtivos, textContador;
    private Chip chipData, chipPendentes, chipLimpar;
    
    private Date dataFiltroSelecionada = null;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
    private SimpleDateFormat dateFormatDisplay = new SimpleDateFormat("dd/MM", Locale.getDefault());

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_ticket_list, container, false);
        
        // Inicializar views
        recyclerView = view.findViewById(R.id.recycler_view_chamados);
        editPesquisar = view.findViewById(R.id.edit_pesquisar);
        textFiltrosAtivos = view.findViewById(R.id.text_filtros_ativos);
        textContador = view.findViewById(R.id.text_paginacao);
        chipData = view.findViewById(R.id.chip_data);
        chipPendentes = view.findViewById(R.id.chip_pendentes);
        chipLimpar = view.findViewById(R.id.chip_limpar);
        
        // Configurar RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ChamadoAdapter();
        adapter.setOnItemClickListener(this);
        recyclerView.setAdapter(adapter);

        // Configurar ViewModel
        viewModel = new ViewModelProvider(this).get(ChamadoViewModel.class);
        
        // Observar todos os chamados - carrega automaticamente
        viewModel.getTodosChamados().observe(getViewLifecycleOwner(), chamados -> {
            if (chamados != null) {
                aplicarFiltrosEAtualizar(chamados);
            }
        });

        // Configurar pesquisa em tempo real
        editPesquisar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                List<Chamado> chamados = viewModel.getTodosChamados().getValue();
                if (chamados != null) {
                    aplicarFiltrosEAtualizar(chamados);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Chip de Data
        chipData.setOnClickListener(v -> mostrarDatePicker());
        
        // Chip de Pendentes
        chipPendentes.setOnCheckedChangeListener((buttonView, isChecked) -> {
            List<Chamado> chamados = viewModel.getTodosChamados().getValue();
            if (chamados != null) {
                aplicarFiltrosEAtualizar(chamados);
            }
        });

        // Chip Limpar - limpa todos os filtros
        chipLimpar.setOnClickListener(v -> limparTodosFiltros());

        // FAB para adicionar chamado
        FloatingActionButton fabAdd = view.findViewById(R.id.fab_add_chamado);
        fabAdd.setOnClickListener(v -> onAddClick());

        return view;
    }
    
    private void aplicarFiltrosEAtualizar(List<Chamado> todosChamados) {
        List<Chamado> filtrados = new ArrayList<>();
        
        String pesquisa = editPesquisar.getText().toString().toLowerCase().trim();
        boolean apenasPendentes = chipPendentes.isChecked();
        
        for (Chamado chamado : todosChamados) {
            boolean incluir = true;
            
            // Filtro de pesquisa
            if (!pesquisa.isEmpty()) {
                String descricao = chamado.getDescricao() != null ? chamado.getDescricao().toLowerCase() : "";
                String empresa = chamado.getEmpresaNome() != null ? chamado.getEmpresaNome().toLowerCase() : "";
                if (!descricao.contains(pesquisa) && !empresa.contains(pesquisa)) {
                    incluir = false;
                }
            }
            
            // Filtro de data
            if (incluir && dataFiltroSelecionada != null) {
                Date horaInicio = chamado.getHoraInicio();
                if (horaInicio != null && !isMesmoDia(horaInicio, dataFiltroSelecionada)) {
                    incluir = false;
                }
            }
            
            // Filtro de pendentes
            if (incluir && apenasPendentes) {
                if (chamado.isConcluido()) {
                    incluir = false;
                }
            }
            
            if (incluir) {
                filtrados.add(chamado);
            }
        }
        
        // Ordenar por data do mais recente para o mais antigo
        filtrados.sort((c1, c2) -> {
            Date d1 = c1.getHoraInicio();
            Date d2 = c2.getHoraInicio();
            if (d1 == null && d2 == null) return 0;
            if (d1 == null) return 1;
            if (d2 == null) return -1;
            return d2.compareTo(d1);
        });
        
        adapter.setChamados(filtrados);
        atualizarTextoFiltros(filtrados.size());
    }
    
    private void mostrarDatePicker() {
        Calendar calendar = Calendar.getInstance();
        
        if (dataFiltroSelecionada != null) {
            calendar.setTime(dataFiltroSelecionada);
        }
        
        int ano = calendar.get(Calendar.YEAR);
        int mes = calendar.get(Calendar.MONTH);
        int dia = calendar.get(Calendar.DAY_OF_MONTH);
        
        DatePickerDialog datePickerDialog = new DatePickerDialog(
            requireContext(),
            (view, year, month, dayOfMonth) -> {
                Calendar dataSelecionada = Calendar.getInstance();
                dataSelecionada.set(year, month, dayOfMonth, 0, 0, 0);
                dataFiltroSelecionada = dataSelecionada.getTime();
                
                chipData.setText("📅 " + dateFormatDisplay.format(dataFiltroSelecionada));
                chipData.setChipBackgroundColorResource(android.R.color.holo_orange_dark);
                
                List<Chamado> chamados = viewModel.getTodosChamados().getValue();
                if (chamados != null) {
                    aplicarFiltrosEAtualizar(chamados);
                }
            },
            ano, mes, dia
        );
        
        datePickerDialog.setTitle("Selecionar Data");
        datePickerDialog.show();
    }
    
    private void limparTodosFiltros() {
        // Limpar pesquisa
        editPesquisar.setText("");
        
        // Limpar data
        dataFiltroSelecionada = null;
        chipData.setText("📅 Data");
        chipData.setChipBackgroundColorResource(android.R.color.holo_green_dark);
        
        // Desmarcar pendentes
        chipPendentes.setChecked(false);
        
        // Recarregar dados
        List<Chamado> chamados = viewModel.getTodosChamados().getValue();
        if (chamados != null) {
            aplicarFiltrosEAtualizar(chamados);
        }
        
        Toast.makeText(getContext(), "Filtros limpos", Toast.LENGTH_SHORT).show();
    }
    
    private void atualizarTextoFiltros(int totalItens) {
        List<String> filtrosAtivos = new ArrayList<>();
        
        if (dataFiltroSelecionada != null) {
            filtrosAtivos.add("Data: " + dateFormat.format(dataFiltroSelecionada));
        }
        
        if (chipPendentes.isChecked()) {
            filtrosAtivos.add("Pendentes");
        }
        
        String pesquisa = editPesquisar.getText().toString().trim();
        if (!pesquisa.isEmpty()) {
            filtrosAtivos.add("Pesquisa: '" + pesquisa + "'");
        }
        
        textContador.setText(totalItens + " chamados");
        
        if (filtrosAtivos.isEmpty()) {
            textFiltrosAtivos.setText("Todos os chamados");
            textFiltrosAtivos.setTextColor(0xFFAAAAAA);
        } else {
            textFiltrosAtivos.setText(String.join(" • ", filtrosAtivos));
            textFiltrosAtivos.setTextColor(0xFF4CAF50);
        }
    }
    
    private boolean isMesmoDia(Date data1, Date data2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(data1);
        cal2.setTime(data2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    private void onAddClick() {
        Navigation.findNavController(requireView()).navigate(R.id.action_lista_to_add_edit);
    }

    @Override
    public void onEditClick(Chamado chamado) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("chamado", chamado);
        Navigation.findNavController(requireView()).navigate(R.id.action_lista_to_add_edit, bundle);
    }

    @Override
    public void onDeleteClick(Chamado chamado) {
        viewModel.deletar(chamado);
        Toast.makeText(getContext(), "Chamado excluído", Toast.LENGTH_SHORT).show();
        
        List<Chamado> chamados = viewModel.getTodosChamados().getValue();
        if (chamados != null) {
            aplicarFiltrosEAtualizar(chamados);
        }
    }
}
