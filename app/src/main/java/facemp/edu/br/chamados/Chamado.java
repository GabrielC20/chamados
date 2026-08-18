package facemp.edu.br.chamados;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;
import java.util.Date;

@Entity(tableName = "chamados")
public class Chamado implements Serializable {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String descricao;
    private Date horaInicio;
    private Date horaFim;
    private boolean concluido;
    private int empresaId;
    private String empresaNome;

    // Campos de localização
    private Double latitude;
    private Double longitude;
    private String localizacao;

    @Ignore
    public Chamado(String descricao, Date horaInicio, Date horaFim, boolean concluido) {
        this.descricao = descricao;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.concluido = concluido;
    }

    public Chamado(String descricao,
                   Date horaInicio,
                   Date horaFim,
                   boolean concluido,
                   int empresaId,
                   String empresaNome) {

        this.descricao = descricao;
        this.horaInicio = horaInicio;
        this.horaFim = horaFim;
        this.concluido = concluido;
        this.empresaId = empresaId;
        this.empresaNome = empresaNome;
    }


    @Ignore
    public Chamado(String descricao,
                   Date horaInicio,
                   Date horaFim,
                   boolean concluido,
                   int empresaId,
                   String empresaNome,
                   Double latitude,
                   Double longitude,
                   String localizacao) {

        this(descricao, horaInicio, horaFim, concluido, empresaId, empresaNome);
        this.latitude = latitude;
        this.longitude = longitude;
        this.localizacao = localizacao;
    }

    // Getters e Setters continuam iguais...


    // Getters e Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Date getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(Date horaInicio) {
        this.horaInicio = horaInicio;
    }

    public Date getHoraFim() {
        return horaFim;
    }

    public void setHoraFim(Date horaFim) {
        this.horaFim = horaFim;
    }

    public boolean isConcluido() {
        return concluido;
    }

    public void setConcluido(boolean concluido) {
        this.concluido = concluido;
    }

    public int getEmpresaId() {
        return empresaId;
    }

    public void setEmpresaId(int empresaId) {
        this.empresaId = empresaId;
    }

    public String getEmpresaNome() {
        return empresaNome;
    }

    public void setEmpresaNome(String empresaNome) {
        this.empresaNome = empresaNome;
    }
    
    // Getters e Setters de localização
    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }
}
