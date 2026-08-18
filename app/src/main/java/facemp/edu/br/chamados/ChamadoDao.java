package facemp.edu.br.chamados;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.Date;
import java.util.List;


@Dao
public interface ChamadoDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void inserir(Chamado chamado);

    @Update
    void atualizar(Chamado chamado);

    @Delete
    void deletar(Chamado chamado);

    @Query("SELECT * FROM chamados ORDER BY id ASC")
    LiveData<List<Chamado>> getTodosChamados();

    @Query("SELECT * FROM chamados WHERE horaInicio BETWEEN :dataInicio AND :dataFim ORDER BY horaInicio ASC")
    List<Chamado> getChamadosPorPeriodo(Date dataInicio, Date dataFim);

    // Queries para Dashboard
    @Query("SELECT COUNT(*) FROM chamados WHERE horaInicio BETWEEN :dataInicio AND :dataFim")
    int countChamadosPorPeriodo(Date dataInicio, Date dataFim);

    @Query("SELECT COUNT(*) FROM chamados WHERE concluido = 1")
    int countChamadosConcluidos();

    @Query("SELECT COUNT(*) FROM chamados WHERE concluido = 0")
    int countChamadosPendentes();

    @Query("SELECT COUNT(*) FROM chamados")
    int countTotalChamados();

    @Query("SELECT * FROM chamados WHERE concluido = 1 AND horaFim IS NOT NULL")
    List<Chamado> getChamadosConcluidosComTempo();

    // Queries para filtros avançados da lista
    @Query("SELECT * FROM chamados WHERE date(horaInicio/1000, 'unixepoch', 'localtime') = date(:data/1000, 'unixepoch', 'localtime') ORDER BY horaInicio DESC")
    LiveData<List<Chamado>> getChamadosPorData(Date data);

    @Query("SELECT * FROM chamados WHERE concluido = 0 ORDER BY horaInicio DESC")
    LiveData<List<Chamado>> getChamadosPendentes();

    @Query("SELECT * FROM chamados WHERE concluido = :concluido AND date(horaInicio/1000, 'unixepoch', 'localtime') = date(:data/1000, 'unixepoch', 'localtime') ORDER BY horaInicio DESC")
    LiveData<List<Chamado>> getChamadosPorDataEStatus(Date data, boolean concluido);

    @Query("SELECT * FROM chamados WHERE (descricao LIKE '%' || :pesquisa || '%' OR empresaNome LIKE '%' || :pesquisa || '%') AND concluido = :concluido ORDER BY horaInicio DESC")
    LiveData<List<Chamado>> getChamadosPorPesquisaEStatus(String pesquisa, boolean concluido);

    @Query("SELECT * FROM chamados WHERE (descricao LIKE '%' || :pesquisa || '%' OR empresaNome LIKE '%' || :pesquisa || '%') AND date(horaInicio/1000, 'unixepoch', 'localtime') = date(:data/1000, 'unixepoch', 'localtime') ORDER BY horaInicio DESC")
    LiveData<List<Chamado>> getChamadosPorPesquisaEData(String pesquisa, Date data);

    @Query("SELECT * FROM chamados WHERE (descricao LIKE '%' || :pesquisa || '%' OR empresaNome LIKE '%' || :pesquisa || '%') AND concluido = :concluido AND date(horaInicio/1000, 'unixepoch', 'localtime') = date(:data/1000, 'unixepoch', 'localtime') ORDER BY horaInicio DESC")
    LiveData<List<Chamado>> getChamadosPorPesquisaDataEStatus(String pesquisa, Date data, boolean concluido);
}
