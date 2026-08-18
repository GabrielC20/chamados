package facemp.edu.br.chamados;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;


public class ChamadoViewModel extends AndroidViewModel {

    private ChamadoRepository repository;
    private LiveData<List<Chamado>> todosChamados;
    
    // Filtros
    private MutableLiveData<String> pesquisa = new MutableLiveData<>("");
    private MutableLiveData<Date> dataFiltro = new MutableLiveData<>();
    private MutableLiveData<Boolean> mostrarApenasPendentes = new MutableLiveData<>(false);
    private MutableLiveData<Integer> paginaAtual = new MutableLiveData<>(0);
    
    // Paginação
    private static final int ITENS_POR_PAGINA = 10;
    private MutableLiveData<List<Chamado>> chamadosPaginados = new MutableLiveData<>();
    private MutableLiveData<Integer> totalPaginas = new MutableLiveData<>(1);
    private MutableLiveData<Integer> totalItens = new MutableLiveData<>(0);

    public ChamadoViewModel(@NonNull Application application) {
        super(application);
        repository = new ChamadoRepository(application);
        todosChamados = repository.getTodosChamados();
    }

    public void inserir(Chamado chamado) {
        repository.inserir(chamado);
    }

    public void atualizar(Chamado chamado) {
        repository.atualizar(chamado);
    }

    public void deletar(Chamado chamado) {
        repository.deletar(chamado);
    }

    public LiveData<List<Chamado>> getTodosChamados() {
        return todosChamados;
    }

    public void getChamadosPorPeriodo(Date dataInicio, Date dataFim, ChamadoRepository.ChamadosCallback callback) {
        repository.getChamadosPorPeriodo(dataInicio, dataFim, callback);
    }
    
    // Métodos para filtros
    public void setPesquisa(String texto) {
        pesquisa.setValue(texto);
        paginaAtual.setValue(0); // Reset para primeira página
    }
    
    public void setDataFiltro(Date data) {
        dataFiltro.setValue(data);
        paginaAtual.setValue(0);
    }
    
    public void limparDataFiltro() {
        dataFiltro.setValue(null);
        paginaAtual.setValue(0);
    }
    
    public void setMostrarApenasPendentes(boolean apenasPendentes) {
        mostrarApenasPendentes.setValue(apenasPendentes);
        paginaAtual.setValue(0);
    }
    
    public LiveData<Boolean> getMostrarApenasPendentes() {
        return mostrarApenasPendentes;
    }
    
    // Métodos para paginação
    public void proximaPagina() {
        Integer atual = paginaAtual.getValue();
        Integer total = totalPaginas.getValue();
        if (atual != null && total != null && atual < total - 1) {
            paginaAtual.setValue(atual + 1);
        }
    }
    
    public void paginaAnterior() {
        Integer atual = paginaAtual.getValue();
        if (atual != null && atual > 0) {
            paginaAtual.setValue(atual - 1);
        }
    }
    
    public void irParaPagina(int pagina) {
        Integer total = totalPaginas.getValue();
        if (pagina >= 0 && total != null && pagina < total) {
            paginaAtual.setValue(pagina);
        }
    }
    
    public LiveData<Integer> getPaginaAtual() {
        return paginaAtual;
    }
    
    public LiveData<Integer> getTotalPaginas() {
        return totalPaginas;
    }
    
    public LiveData<Integer> getTotalItens() {
        return totalItens;
    }
    
    // Método principal para obter chamados filtrados e paginados
    public LiveData<List<Chamado>> getChamadosFiltrados() {
        return Transformations.switchMap(pesquisa, pesquisaTexto -> {
            return Transformations.switchMap(dataFiltro, data -> {
                return Transformations.switchMap(mostrarApenasPendentes, apenasPendentes -> {
                    return Transformations.switchMap(paginaAtual, pagina -> {
                        return Transformations.map(todosChamados, listaCompleta -> {
                            if (listaCompleta == null) return new ArrayList<>();
                            
                            List<Chamado> filtrados = new ArrayList<>();
                            String pesquisaLower = pesquisaTexto != null ? pesquisaTexto.toLowerCase() : "";
                            
                            for (Chamado chamado : listaCompleta) {
                                boolean incluir = true;
                                
                                // Filtro de pesquisa
                                if (!pesquisaLower.isEmpty()) {
                                    String descricao = chamado.getDescricao() != null ? chamado.getDescricao().toLowerCase() : "";
                                    String empresa = chamado.getEmpresaNome() != null ? chamado.getEmpresaNome().toLowerCase() : "";
                                    if (!descricao.contains(pesquisaLower) && !empresa.contains(pesquisaLower)) {
                                        incluir = false;
                                    }
                                }
                                
                                // Filtro de data
                                if (incluir && data != null) {
                                    Date horaInicio = chamado.getHoraInicio();
                                    if (horaInicio != null && !isMesmoDia(horaInicio, data)) {
                                        incluir = false;
                                    }
                                }
                                
                                // Filtro de pendentes
                                if (incluir && apenasPendentes != null && apenasPendentes) {
                                    if (chamado.isConcluido()) {
                                        incluir = false;
                                    }
                                }
                                
                                if (incluir) {
                                    filtrados.add(chamado);
                                }
                            }
                            
                            // Atualiza totais
                            totalItens.setValue(filtrados.size());
                            int totalPags = (int) Math.ceil((double) filtrados.size() / ITENS_POR_PAGINA);
                            if (totalPags < 1) totalPags = 1;
                            totalPaginas.setValue(totalPags);
                            
                            // Ajusta página atual se necessário
                            int paginaAjustada = pagina != null ? pagina : 0;
                            if (paginaAjustada >= totalPags) {
                                paginaAjustada = totalPags - 1;
                                paginaAtual.setValue(paginaAjustada);
                            }
                            
                            // Paginação
                            int inicio = paginaAjustada * ITENS_POR_PAGINA;

                            int fim = Math.min(inicio + ITENS_POR_PAGINA, filtrados.size());
                            
                            if (inicio < filtrados.size()) {
                                return filtrados.subList(inicio, fim);
                            } else {
                                return new ArrayList<Chamado>();
                            }
                        });
                    });
                });
            });
        });
    }
    
    private boolean isMesmoDia(Date data1, Date data2) {
        Calendar cal1 = Calendar.getInstance();
        Calendar cal2 = Calendar.getInstance();
        cal1.setTime(data1);
        cal2.setTime(data2);
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
               cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }
    
    // Métodos diretos para filtros específicos (alternativa ao filtro em memória)
    public LiveData<List<Chamado>> getChamadosPendentes() {
        return repository.getChamadosPendentes();
    }
    
    public LiveData<List<Chamado>> getChamadosPorData(Date data) {
        return repository.getChamadosPorData(data);
    }
}
