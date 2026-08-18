package facemp.edu.br.chamados;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;


public class FragmentoAdicionarEditarChamado extends Fragment {

    private EditText editDescricao, editHoraInicio, editHoraFim;
    private AutoCompleteTextView dropdownEmpresa;
    private CheckBox checkboxConcluido;
    private Button btnSalvar, btnCancelar;

    // Elementos de localização
    private TextView textLocalizacao;
    private Button btnCapturarLocalizacao;
    private FusedLocationProviderClient fusedLocationClient;
    private double latitude = 0;
    private double longitude = 0;
    private String localizacao = "";
    private static final int LOCATION_PERMISSION_CODE = 1001;
    private CancellationTokenSource cancellationTokenSource;
    private LocationCallback locationCallback;


    private ChamadoViewModel viewModel;
    private EmpresaViewModel empresaViewModel;
    private Chamado chamadoAtual;

    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());
    private Calendar calendarInicio = Calendar.getInstance();
    private Calendar calendarFim = Calendar.getInstance();

    private List<Empresa> empresas = new ArrayList<>();
    private int empresaIdSelecionada = -1;
    private String empresaNomeSelecionado = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_add_edit_ticket, container, false);

        editDescricao = view.findViewById(R.id.edit_descricao);
        editHoraInicio = view.findViewById(R.id.edit_hora_inicio);
        editHoraFim = view.findViewById(R.id.edit_hora_fim);
        dropdownEmpresa = view.findViewById(R.id.dropdown_empresa);
        checkboxConcluido = view.findViewById(R.id.checkbox_concluido);
        btnSalvar = view.findViewById(R.id.btn_salvar);
        btnCancelar = view.findViewById(R.id.btn_cancelar);

        // Elementos de localização
        textLocalizacao = view.findViewById(R.id.text_localizacao);
        btnCapturarLocalizacao = view.findViewById(R.id.btn_capturar_localizacao);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        btnCapturarLocalizacao.setOnClickListener(v -> capturarLocalizacao());

        viewModel = new ViewModelProvider(this).get(ChamadoViewModel.class);
        empresaViewModel = new ViewModelProvider(this).get(EmpresaViewModel.class);

        empresaViewModel.getTodasEmpresas().observe(getViewLifecycleOwner(), empresasList -> {
            empresas = empresasList;
            List<String> nomesEmpresas = new ArrayList<>();
            for (Empresa empresa : empresasList) {
                nomesEmpresas.add(empresa.getNome());
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(),
                    android.R.layout.simple_dropdown_item_1line, nomesEmpresas);
            dropdownEmpresa.setAdapter(adapter);
        });

        if (getArguments() != null && getArguments().containsKey("chamado")) {
            chamadoAtual = (Chamado) getArguments().getSerializable("chamado");
            preencherCampos();
        }

        configurarDateTimePickers();
        configurarBotoes();
        configurarDropdownEmpresa();

        return view;
    }

    private void capturarLocalizacao() {
        // Verificar se o serviço de localização está ativado
        if (!isLocationEnabled()) {
            Toast.makeText(getContext(),
                    "Por favor, ative a localização (GPS) nas configurações do dispositivo",
                    Toast.LENGTH_LONG).show();
            
            // Abrir configurações de localização
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
            return;
        }

        // Verificar permissões
        if (ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(requireActivity(),
                    new String[]{
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_CODE);
            return;
        }

        // Mostrar feedback ao usuário
        Toast.makeText(getContext(),
                "Obtendo localização... Aguarde.",
                Toast.LENGTH_SHORT).show();

        // Tentar obter localização atual com timeout de 10 segundos
        cancellationTokenSource = new CancellationTokenSource();
        
        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                cancellationTokenSource.getToken())
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        processarLocalizacao(location.getLatitude(), location.getLongitude());
                    } else {
                        // Se getCurrentLocation retornar null, tentar com LocationRequest
                        solicitarAtualizacaoLocalizacao();
                    }
                })
                .addOnFailureListener(e -> {
                    // Em caso de falha, tentar com LocationRequest
                    solicitarAtualizacaoLocalizacao();
                });
    }

    private boolean isLocationEnabled() {
        LocationManager locationManager = (LocationManager) requireContext()
                .getSystemService(Context.LOCATION_SERVICE);
        return locationManager != null && 
               (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER));
    }

    private void solicitarAtualizacaoLocalizacao() {
        // Criar LocationRequest para obter localização atual
        LocationRequest locationRequest = new LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 5000)
                .setWaitForAccurateLocation(false)
                .setMinUpdateIntervalMillis(2000)
                .setMaxUpdateDelayMillis(10000)
                .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult.getLastLocation() != null) {
                    android.location.Location location = locationResult.getLastLocation();
                    processarLocalizacao(location.getLatitude(), location.getLongitude());
                    
                    // Parar de receber atualizações
                    fusedLocationClient.removeLocationUpdates(this);
                }
            }
        };

        if (ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ActivityCompat.checkSelfPermission(requireContext(),
                Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            
            fusedLocationClient.requestLocationUpdates(
                    locationRequest,
                    locationCallback,
                    Looper.getMainLooper());
            
            // Timeout de 15 segundos para LocationRequest
            new android.os.Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (locationCallback != null) {
                    fusedLocationClient.removeLocationUpdates(locationCallback);
                    if (latitude == 0 && longitude == 0) {
                        Toast.makeText(getContext(),
                                "Não foi possível obter localização. Verifique se o GPS está ativado.",
                                Toast.LENGTH_LONG).show();
                    }
                }
            }, 15000);
        }
    }

    private void processarLocalizacao(double lat, double lng) {
        latitude = lat;
        longitude = lng;

        // Obter o endereço usando LocalizacaoUtil
        localizacao = LocalizacaoUtil.getEndereco(
                requireContext(),
                latitude,
                longitude);

        // Exibir a localização no TextView
        textLocalizacao.setText(localizacao);
        
        Toast.makeText(getContext(),
                "Localização obtida com sucesso!",
                Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onPause() {
        super.onPause();
        // Cancelar requisições pendentes
        if (cancellationTokenSource != null) {
            cancellationTokenSource.cancel();
        }
        if (locationCallback != null) {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE) {
            // Verificar se pelo menos uma permissão foi concedida
            boolean permissaoConcedida = false;
            for (int result : grantResults) {
                if (result == PackageManager.PERMISSION_GRANTED) {
                    permissaoConcedida = true;
                    break;
                }
            }
            
            if (permissaoConcedida) {
                capturarLocalizacao();
            } else {
                Toast.makeText(getContext(),
                        "Permissão de localização negada. Não será possível capturar a localização.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }


    private void configurarDropdownEmpresa() {
        dropdownEmpresa.setOnItemClickListener((parent, view, position, id) -> {
            Empresa empresaSelecionada = empresas.get(position);
            empresaIdSelecionada = empresaSelecionada.getId();
            empresaNomeSelecionado = empresaSelecionada.getNome();
        });
    }

    private void preencherCampos() {
        if (chamadoAtual != null) {
            editDescricao.setText(chamadoAtual.getDescricao());
            if (chamadoAtual.getHoraInicio() != null) {
                editHoraInicio.setText(dateFormat.format(chamadoAtual.getHoraInicio()));
                calendarInicio.setTime(chamadoAtual.getHoraInicio());
            }
            if (chamadoAtual.getHoraFim() != null) {
                editHoraFim.setText(dateFormat.format(chamadoAtual.getHoraFim()));
                calendarFim.setTime(chamadoAtual.getHoraFim());
            }
            checkboxConcluido.setChecked(chamadoAtual.isConcluido());

            if (chamadoAtual.getEmpresaNome() != null && !chamadoAtual.getEmpresaNome().isEmpty()) {
                dropdownEmpresa.setText(chamadoAtual.getEmpresaNome(), false);
                empresaIdSelecionada = chamadoAtual.getEmpresaId();
                empresaNomeSelecionado = chamadoAtual.getEmpresaNome();
            }

            // Preencher localização
            if (chamadoAtual.getLocalizacao() != null && !chamadoAtual.getLocalizacao().isEmpty()) {
                textLocalizacao.setText(chamadoAtual.getLocalizacao());
                latitude = chamadoAtual.getLatitude();
                longitude = chamadoAtual.getLongitude();
                localizacao = chamadoAtual.getLocalizacao();
            }
        }
    }

    private void configurarDateTimePickers() {
        editHoraInicio.setOnClickListener(v -> mostrarDateTimePicker(true));
        editHoraFim.setOnClickListener(v -> mostrarDateTimePicker(false));
    }

    private void mostrarDateTimePicker(boolean isInicio) {
        Calendar calendar = isInicio ? calendarInicio : calendarFim;
        DatePickerDialog datePicker = new DatePickerDialog(getContext(),
                (view, year, month, dayOfMonth) -> {
                    calendar.set(Calendar.YEAR, year);
                    calendar.set(Calendar.MONTH, month);
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    mostrarTimePicker(isInicio);
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        datePicker.show();
    }

    private void mostrarTimePicker(boolean isInicio) {
        Calendar calendar = isInicio ? calendarInicio : calendarFim;
        TimePickerDialog timePicker = new TimePickerDialog(getContext(),
                (view, hourOfDay, minute) -> {
                    calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    calendar.set(Calendar.MINUTE, minute);
                    EditText editText = isInicio ? editHoraInicio : editHoraFim;
                    editText.setText(dateFormat.format(calendar.getTime()));
                },
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                true);
        timePicker.show();
    }

    private void configurarBotoes() {
        btnSalvar.setOnClickListener(v -> salvarChamado());
        btnCancelar.setOnClickListener(v -> Navigation.findNavController(requireView()).navigateUp());
    }

    private void salvarChamado() {
        String descricao = editDescricao.getText().toString().trim();
        if (descricao.isEmpty()) {
            Toast.makeText(getContext(), "Descrição é obrigatória", Toast.LENGTH_SHORT).show();
            return;
        }

        Date horaInicio = null, horaFim = null;
        try {
            if (!editHoraInicio.getText().toString().isEmpty()) {
                horaInicio = dateFormat.parse(editHoraInicio.getText().toString());
            }
            if (!editHoraFim.getText().toString().isEmpty()) {
                horaFim = dateFormat.parse(editHoraFim.getText().toString());
            }
        } catch (ParseException e) {
            Toast.makeText(getContext(), "Erro ao parsear data/hora", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean concluido = checkboxConcluido.isChecked();

        Chamado novoChamado;
        if (chamadoAtual == null) {
            // Novo chamado
            if (latitude != 0 && longitude != 0) {
                // Com localização
                if (empresaIdSelecionada > 0) {
                    novoChamado = new Chamado(descricao, horaInicio, horaFim, concluido, 
                            empresaIdSelecionada, empresaNomeSelecionado, 
                            latitude, longitude, localizacao);
                } else {
                    novoChamado = new Chamado(descricao, horaInicio, horaFim, concluido, 
                            0, "", latitude, longitude, localizacao);
                }
            } else {
                // Sem localização
                if (empresaIdSelecionada > 0) {
                    novoChamado = new Chamado(descricao, horaInicio, horaFim, concluido, 
                            empresaIdSelecionada, empresaNomeSelecionado);
                } else {
                    novoChamado = new Chamado(descricao, horaInicio, horaFim, concluido);
                }
            }
            viewModel.inserir(novoChamado);
            Toast.makeText(getContext(), "Chamado adicionado", Toast.LENGTH_SHORT).show();
        } else {
            // Atualizar chamado existente
            chamadoAtual.setDescricao(descricao);
            chamadoAtual.setHoraInicio(horaInicio);
            chamadoAtual.setHoraFim(horaFim);
            chamadoAtual.setConcluido(concluido);
            chamadoAtual.setEmpresaId(empresaIdSelecionada);
            chamadoAtual.setEmpresaNome(empresaNomeSelecionado);
            
            // Salvar localização se foi capturada
            if (latitude != 0 && longitude != 0) {
                chamadoAtual.setLatitude(latitude);
                chamadoAtual.setLongitude(longitude);
                chamadoAtual.setLocalizacao(localizacao);
            }
            
            viewModel.atualizar(chamadoAtual);
            Toast.makeText(getContext(), "Chamado atualizado", Toast.LENGTH_SHORT).show();
        }

        Navigation.findNavController(requireView()).navigateUp();
    }
}
