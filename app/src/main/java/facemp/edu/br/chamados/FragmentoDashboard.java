package facemp.edu.br.chamados;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.button.MaterialButton;

public class FragmentoDashboard extends Fragment {

    private TextView tvTotalDia, tvTotalMes, tvTotalAno, tvTotalGeral;
    private TextView tvConcluidos, tvPendentes;
    private TextView tvMediaTempo, tvPeriodoSelecionado;
    private TextView tvPeriodoFiltro, tvFiltroAtivo;
    private TextView tvDataInicio, tvDataFim;

    private RadioGroup rgPeriodoMedia;
    private RadioButton rbDia, rbMes, rbAno;

    private MaterialCardView btnDataInicio, btnDataFim;
    private MaterialButton btnLimparFiltro;

    private ChamadoDao chamadoDao;
    private ExecutorService executorService;
    private AtomicBoolean isFragmentValid = new AtomicBoolean(false);

    private Date dataInicioFiltro = null;
    private Date dataFimFiltro = null;
    private boolean filtroAtivo = false;

    // Bundle keys para restaurar estado
    private static final String KEY_DATA_INICIO = "data_inicio_filtro";
    private static final String KEY_DATA_FIM = "data_fim_filtro";
    private static final String KEY_FILTRO_ATIVO = "filtro_ativo";

    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd/MM/yyyy", new Locale("pt", "BR"));

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Restaurar estado se disponível
        if (savedInstanceState != null) {
            long dataInicioMillis = savedInstanceState.getLong(KEY_DATA_INICIO, -1);
            long dataFimMillis = savedInstanceState.getLong(KEY_DATA_FIM, -1);
            filtroAtivo = savedInstanceState.getBoolean(KEY_FILTRO_ATIVO, false);
            
            if (dataInicioMillis > 0) {
                dataInicioFiltro = new Date(dataInicioMillis);
            }
            if (dataFimMillis > 0) {
                dataFimFiltro = new Date(dataFimMillis);
            }
        }
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        // Salvar estado do filtro
        if (dataInicioFiltro != null) {
            outState.putLong(KEY_DATA_INICIO, dataInicioFiltro.getTime());
        }
        if (dataFimFiltro != null) {
            outState.putLong(KEY_DATA_FIM, dataFimFiltro.getTime());
        }
        outState.putBoolean(KEY_FILTRO_ATIVO, filtroAtivo);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_dashboard, container, false);

        // TextViews
        tvTotalDia = view.findViewById(R.id.tvTotalDia);
        tvTotalMes = view.findViewById(R.id.tvTotalMes);
        tvTotalAno = view.findViewById(R.id.tvTotalAno);
        tvTotalGeral = view.findViewById(R.id.tvTotalGeral);
        tvConcluidos = view.findViewById(R.id.tvConcluidos);
        tvPendentes = view.findViewById(R.id.tvPendentes);
        tvMediaTempo = view.findViewById(R.id.tvMediaTempo);
        tvPeriodoSelecionado = view.findViewById(R.id.tvPeriodoSelecionado);
        tvPeriodoFiltro = view.findViewById(R.id.tvPeriodoFiltro);
        tvFiltroAtivo = view.findViewById(R.id.tvFiltroAtivo);
        tvDataInicio = view.findViewById(R.id.tvDataInicio);
        tvDataFim = view.findViewById(R.id.tvDataFim);

        // Radios
        rgPeriodoMedia = view.findViewById(R.id.rgPeriodoMedia);
        rbDia = view.findViewById(R.id.rbDia);
        rbMes = view.findViewById(R.id.rbMes);
        rbAno = view.findViewById(R.id.rbAno);

        // Botões
        btnDataInicio = view.findViewById(R.id.btnDataInicio);
        btnDataFim = view.findViewById(R.id.btnDataFim);
        btnLimparFiltro = view.findViewById(R.id.btnLimparFiltro);

        // Verificar contexto antes de acessar
        if (!isAdded() || requireContext() == null) {
            return view;
        }

        try {
            chamadoDao = AppDatabase.getDatabase(requireContext()).chamadoDao();
        } catch (Exception e) {
            e.printStackTrace();
            return view;
        }

        // Usar aplicação context para evitar memory leaks
        executorService = Executors.newSingleThreadExecutor();

        // Remover listener anterior para evitar duplicatas
        rgPeriodoMedia.setOnCheckedChangeListener(null);
        rgPeriodoMedia.setOnCheckedChangeListener((group, checkedId) -> {
            if (isFragmentValid.get()) {
                atualizarMediaTempo();
            }
        });

        btnDataInicio.setOnClickListener(v -> {
            if (isFragmentValid.get()) {
                mostrarDatePicker(true);
            }
        });
        btnDataFim.setOnClickListener(v -> {
            if (isFragmentValid.get()) {
                mostrarDatePicker(false);
            }
        });
        btnLimparFiltro.setOnClickListener(v -> {
            if (isFragmentValid.get()) {
                limparFiltro();
            }
        });

        // Restaurar interface de filtro se havia filtro ativo
        if (filtroAtivo && dataInicioFiltro != null && dataFimFiltro != null) {
            tvDataInicio.setText(dateFormat.format(dataInicioFiltro));
            tvDataFim.setText(dateFormat.format(dataFimFiltro));
            atualizarInterfaceFiltro();
        }

        isFragmentValid.set(true);
        carregarDados();

        return view;
    }

    // Método para verificar se o fragment está válido para UI updates
    private boolean isFragmentReady() {
        return isAdded() && getView() != null && isFragmentValid.get();
    }

    private void mostrarDatePicker(boolean isDataInicio) {
        if (!isFragmentReady()) return;

        Calendar cal = Calendar.getInstance();

        // Verificar se ainda está attached
        if (!isAdded()) return;

        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    // Verificar se o fragment ainda está válido após o DatePicker
                    if (!isFragmentReady()) return;

                    Calendar selected = Calendar.getInstance();
                    selected.set(year, month, dayOfMonth);

                    if (isDataInicio) {
                        selected.set(Calendar.HOUR_OF_DAY, 0);
                        selected.set(Calendar.MINUTE, 0);
                        selected.set(Calendar.SECOND, 0);
                        selected.set(Calendar.MILLISECOND, 0);

                        dataInicioFiltro = selected.getTime();
                        if (tvDataInicio != null) {
                            tvDataInicio.setText(dateFormat.format(dataInicioFiltro));
                        }

                    } else {
                        selected.set(Calendar.HOUR_OF_DAY, 23);
                        selected.set(Calendar.MINUTE, 59);
                        selected.set(Calendar.SECOND, 59);
                        selected.set(Calendar.MILLISECOND, 999);

                        dataFimFiltro = selected.getTime();
                        if (tvDataFim != null) {
                            tvDataFim.setText(dateFormat.format(dataFimFiltro));
                        }
                    }

                    if (dataInicioFiltro != null && dataFimFiltro != null) {

                        if (dataInicioFiltro.after(dataFimFiltro)) {
                            Date temp = dataInicioFiltro;
                            dataInicioFiltro = dataFimFiltro;
                            dataFimFiltro = temp;

                            if (tvDataInicio != null) {
                                tvDataInicio.setText(dateFormat.format(dataInicioFiltro));
                            }
                            if (tvDataFim != null) {
                                tvDataFim.setText(dateFormat.format(dataFimFiltro));
                            }
                        }

                        filtroAtivo = true;
                        atualizarInterfaceFiltro();
                        carregarDados();
                    }
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
        );

        dialog.setOnDismissListener(dialogInterface -> {
            // Resetar estado quando o dialog é fechado
        });

        try {
            dialog.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void limparFiltro() {
        if (!isFragmentReady()) return;

        dataInicioFiltro = null;
        dataFimFiltro = null;
        filtroAtivo = false;

        if (tvDataInicio != null) {
            tvDataInicio.setText("Início");
        }
        if (tvDataFim != null) {
            tvDataFim.setText("Fim");
        }

        if (tvPeriodoFiltro != null) {
            tvPeriodoFiltro.setText("Período: Todo");
        }
        if (tvFiltroAtivo != null) {
            tvFiltroAtivo.setVisibility(View.GONE);
        }

        carregarDados();
    }

    private void atualizarInterfaceFiltro() {
        if (!isFragmentReady()) return;

        if (dataInicioFiltro != null && dataFimFiltro != null) {
            String periodoTexto =
                    dateFormat.format(dataInicioFiltro) +
                            " até " +
                            dateFormat.format(dataFimFiltro);

            if (tvPeriodoFiltro != null) {
                tvPeriodoFiltro.setText("Período: " + periodoTexto);
            }
            if (tvFiltroAtivo != null) {
                tvFiltroAtivo.setVisibility(View.VISIBLE);
            }
        }
    }

    private void carregarDados() {
        if (executorService == null || executorService.isShutdown()) {
            executorService = Executors.newSingleThreadExecutor();
        }

        executorService.execute(() -> {
            // Verificar se ainda é válido antes de proceder
            if (!isFragmentValid.get()) return;

            Calendar cal = Calendar.getInstance();
            Date hojeFim = cal.getTime();

            cal.set(Calendar.HOUR_OF_DAY, 0);
            cal.set(Calendar.MINUTE, 0);
            cal.set(Calendar.SECOND, 0);
            cal.set(Calendar.MILLISECOND, 0);
            Date hojeInicio = cal.getTime();

            cal.set(Calendar.DAY_OF_MONTH, 1);
            Date mesInicio = cal.getTime();

            cal.set(Calendar.MONTH, Calendar.JANUARY);
            Date anoInicio = cal.getTime();

            int totalDia, totalMes, totalAno, totalGeral, concluidos, pendentes;

            try {
                if (filtroAtivo && dataInicioFiltro != null && dataFimFiltro != null) {

                    totalDia = chamadoDao.countChamadosPorPeriodo(dataInicioFiltro, dataFimFiltro);
                    totalMes = totalDia;
                    totalAno = totalDia;
                    totalGeral = totalDia;

                    List<Chamado> chamados =
                            chamadoDao.getChamadosPorPeriodo(dataInicioFiltro, dataFimFiltro);

                    concluidos = 0;
                    pendentes = 0;

                    if (chamados != null) {
                        for (Chamado c : chamados) {
                            if (c.isConcluido()) concluidos++;
                            else pendentes++;
                        }
                    }

                } else {

                    totalDia = chamadoDao.countChamadosPorPeriodo(hojeInicio, hojeFim);
                    totalMes = chamadoDao.countChamadosPorPeriodo(mesInicio, hojeFim);
                    totalAno = chamadoDao.countChamadosPorPeriodo(anoInicio, hojeFim);
                    totalGeral = chamadoDao.countTotalChamados();
                    concluidos = chamadoDao.countChamadosConcluidos();
                    pendentes = chamadoDao.countChamadosPendentes();
                }
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }

            int finalTotalDia = totalDia;
            int finalTotalMes = totalMes;
            int finalTotalAno = totalAno;
            int finalTotalGeral = totalGeral;
            int finalConcluidos = concluidos;
            int finalPendentes = pendentes;

            // Verificar novamente antes de atualizar UI
            if (!isFragmentValid.get()) return;

            try {
                requireActivity().runOnUiThread(() -> {
                    if (!isFragmentReady()) return;

                    try {
                        if (tvTotalDia != null) tvTotalDia.setText(String.valueOf(finalTotalDia));
                        if (tvTotalMes != null) tvTotalMes.setText(String.valueOf(finalTotalMes));
                        if (tvTotalAno != null) tvTotalAno.setText(String.valueOf(finalTotalAno));
                        if (tvTotalGeral != null) tvTotalGeral.setText(String.valueOf(finalTotalGeral));
                        if (tvConcluidos != null) tvConcluidos.setText(String.valueOf(finalConcluidos));
                        if (tvPendentes != null) tvPendentes.setText(String.valueOf(finalPendentes));

                        atualizarMediaTempo();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private void atualizarMediaTempo() {
        if (!isFragmentReady()) return;
        
        if (executorService == null || executorService.isShutdown()) {
            executorService = Executors.newSingleThreadExecutor();
        }

        executorService.execute(() -> {
            if (!isFragmentValid.get()) return;

            Calendar cal = Calendar.getInstance();
            Date dataInicio;
            Date dataFim;
            String periodoTexto;

            if (filtroAtivo && dataInicioFiltro != null && dataFimFiltro != null) {
                dataInicio = dataInicioFiltro;
                dataFim = dataFimFiltro;
                periodoTexto = "período selecionado";

            } else if (rbDia != null && rbDia.isChecked()) {

                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                dataInicio = cal.getTime();
                dataFim = new Date();
                periodoTexto = "por dia";

            } else if (rbMes != null && rbMes.isChecked()) {

                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                dataInicio = cal.getTime();
                dataFim = new Date();
                periodoTexto = "por mês";

            } else {

                cal.set(Calendar.MONTH, Calendar.JANUARY);
                cal.set(Calendar.DAY_OF_MONTH, 1);
                cal.set(Calendar.HOUR_OF_DAY, 0);
                cal.set(Calendar.MINUTE, 0);
                cal.set(Calendar.SECOND, 0);
                cal.set(Calendar.MILLISECOND, 0);

                dataInicio = cal.getTime();
                dataFim = new Date();
                periodoTexto = "por ano";
            }

            List<Chamado> chamados = null;
            try {
                chamados = chamadoDao.getChamadosConcluidosComTempo();
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }

            long tempoTotal = 0;
            int count = 0;

            if (chamados != null) {
                for (Chamado c : chamados) {

                    if (c.getHoraInicio() != null && c.getHoraFim() != null) {

                        if (c.getHoraInicio().after(dataInicio)
                                && c.getHoraInicio().before(dataFim)) {

                            long tempo =
                                    c.getHoraFim().getTime()
                                            - c.getHoraInicio().getTime();

                            tempoTotal += tempo;
                            count++;
                        }
                    }
                }
            }

            long mediaTempo = count > 0 ? tempoTotal / count : 0;
            String finalPeriodoTexto = periodoTexto;

            if (!isFragmentValid.get()) return;

            try {
                requireActivity().runOnUiThread(() -> {
                    if (!isFragmentReady()) return;

                    try {
                        if (tvMediaTempo != null) {
                            tvMediaTempo.setText(formatarTempo(mediaTempo));
                        }
                        if (tvPeriodoSelecionado != null) {
                            tvPeriodoSelecionado.setText(finalPeriodoTexto);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    private String formatarTempo(long tempoMillis) {

        long horas = tempoMillis / (1000 * 60 * 60);
        long minutos =
                (tempoMillis % (1000 * 60 * 60)) / (1000 * 60);

        if (horas > 0)
            return horas + "h " + minutos + "min";
        else
            return minutos + "min";
    }

    @Override
    public void onDestroyView() {
        isFragmentValid.set(false);
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        isFragmentValid.set(false);
        if (executorService != null) {
            executorService.shutdownNow();
            executorService = null;
        }
        super.onDestroy();
    }
}
