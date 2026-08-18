package facemp.edu.br.chamados;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.NumberPicker;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;
import androidx.lifecycle.ViewModelProvider;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class DialogSelecionarPeriodo extends DialogFragment {

    private Spinner spinnerMes;
    private NumberPicker numberPickerDiaInicio;
    private NumberPicker numberPickerDiaFim;
    private Button btnCancelar;
    private Button btnGerarRelatorio;

    private ChamadoViewModel chamadoViewModel;
    private Calendar calendar;

    private static final String[] MESES = {
            "Janeiro", "Fevereiro", "Março", "Abril", "Maio", "Junho",
            "Julho", "Agosto", "Setembro", "Outubro", "Novembro", "Dezembro"
    };

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireActivity());
        LayoutInflater inflater = requireActivity().getLayoutInflater();
        View view = inflater.inflate(R.layout.fragment_dialog_relatorio, null);

        chamadoViewModel = new ViewModelProvider(requireActivity()).get(ChamadoViewModel.class);
        calendar = Calendar.getInstance();

        inicializarComponentes(view);
        configurarSpinnerMes();
        configurarNumberPickers();
        configurarBotoes();

        builder.setView(view);
        return builder.create();
    }

    private void inicializarComponentes(View view) {
        spinnerMes = view.findViewById(R.id.spinnerMes);
        numberPickerDiaInicio = view.findViewById(R.id.numberPickerDiaInicio);
        numberPickerDiaFim = view.findViewById(R.id.numberPickerDiaFim);
        btnCancelar = view.findViewById(R.id.btnCancelar);
        btnGerarRelatorio = view.findViewById(R.id.btnGerarRelatorio);
    }

    private void configurarSpinnerMes() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                MESES
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMes.setAdapter(adapter);

        // Selecionar mês atual
        int mesAtual = calendar.get(Calendar.MONTH);
        spinnerMes.setSelection(mesAtual);
    }

    private void configurarNumberPickers() {
        // Configurar limites dos NumberPickers
        numberPickerDiaInicio.setMinValue(1);
        numberPickerDiaInicio.setMaxValue(31);
        numberPickerDiaInicio.setValue(1);

        numberPickerDiaFim.setMinValue(1);
        numberPickerDiaFim.setMaxValue(31);

        // Definir dia fim como o último dia do mês atual
        int ultimoDiaMes = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
        numberPickerDiaFim.setValue(ultimoDiaMes);

        // Atualizar max values quando o mês mudar
        spinnerMes.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                atualizarMaxDias(position);
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
    }

    private void atualizarMaxDias(int mes) {
        Calendar tempCal = Calendar.getInstance();
        tempCal.set(Calendar.MONTH, mes);
        int maxDias = tempCal.getActualMaximum(Calendar.DAY_OF_MONTH);

        numberPickerDiaInicio.setMaxValue(maxDias);
        numberPickerDiaFim.setMaxValue(maxDias);

        // Ajustar valores se necessário
        if (numberPickerDiaInicio.getValue() > maxDias) {
            numberPickerDiaInicio.setValue(maxDias);
        }
        if (numberPickerDiaFim.getValue() > maxDias) {
            numberPickerDiaFim.setValue(maxDias);
        }
    }

    private void configurarBotoes() {
        btnCancelar.setOnClickListener(v -> dismiss());

        btnGerarRelatorio.setOnClickListener(v -> gerarRelatorio());
    }

    private void gerarRelatorio() {
        int mesSelecionado = spinnerMes.getSelectedItemPosition();
        int diaInicio = numberPickerDiaInicio.getValue();
        int diaFim = numberPickerDiaFim.getValue();

        // Validar se dia início é menor ou igual ao dia fim
        if (diaInicio > diaFim) {
            Toast.makeText(requireContext(), 
                    "O dia de início deve ser menor ou igual ao dia de fim", 
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Criar datas de início e fim
        Calendar calInicio = Calendar.getInstance();
        calInicio.set(Calendar.MONTH, mesSelecionado);
        calInicio.set(Calendar.DAY_OF_MONTH, diaInicio);
        calInicio.set(Calendar.HOUR_OF_DAY, 0);
        calInicio.set(Calendar.MINUTE, 0);
        calInicio.set(Calendar.SECOND, 0);
        calInicio.set(Calendar.MILLISECOND, 0);

        Calendar calFim = Calendar.getInstance();
        calFim.set(Calendar.MONTH, mesSelecionado);
        calFim.set(Calendar.DAY_OF_MONTH, diaFim);
        calFim.set(Calendar.HOUR_OF_DAY, 23);
        calFim.set(Calendar.MINUTE, 59);
        calFim.set(Calendar.SECOND, 59);
        calFim.set(Calendar.MILLISECOND, 999);

        Date dataInicio = calInicio.getTime();
        Date dataFim = calFim.getTime();

        // Buscar chamados e gerar PDF
        chamadoViewModel.getChamadosPorPeriodo(dataInicio, dataFim, new ChamadoRepository.ChamadosCallback() {
            @Override
            public void onChamadosCarregados(List<Chamado> chamados) {
                if (chamados == null || chamados.isEmpty()) {
                    requireActivity().runOnUiThread(() -> {
                        Toast.makeText(requireContext(), 
                                R.string.nenhum_chamado_periodo, 
                                Toast.LENGTH_LONG).show();
                    });
                    return;
                }

                // Gerar PDF
                GeradorPdfRelatorio geradorPdf = new GeradorPdfRelatorio(requireContext());
                boolean sucesso = geradorPdf.gerarRelatorio(chamados, dataInicio, dataFim);

                requireActivity().runOnUiThread(() -> {
                    if (sucesso) {
                        Toast.makeText(requireContext(), 
                                R.string.relatorio_gerado_sucesso, 
                                Toast.LENGTH_LONG).show();
                        dismiss();
                    } else {
                        Toast.makeText(requireContext(), 
                                R.string.erro_gerar_relatorio, 
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        });
    }
}
