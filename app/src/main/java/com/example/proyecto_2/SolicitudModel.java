package com.example.proyecto_2;

import java.util.List;

public class SolicitudModel {
    private int id;
    private String carrera;
    private String curso;
    private long fechaSolicitud;
    private long fechaUso;
    private String aula;
    private String horaDe;
    private String horaAsta;
    private String celular;
    private List<EquipoModel> equipos;
    private String observaciones;
    private String recepcionistaEntrega;
    private String recepcionistaRecibe;
    private boolean revisionCompleto;
    private UsuarioModel usuario;

    public SolicitudModel(int id, String carrera, String curso, long fechaSolicitud, long fechaUso,
                          String aula, String horaDe, String horaAsta, String celular,
                          List<EquipoModel> equipos, String observaciones, String recepcionistaEntrega,
                          String recepcionistaRecibe, boolean revisionCompleto, UsuarioModel usuario) {
        this.id = id;
        this.carrera = carrera;
        this.curso = curso;
        this.fechaSolicitud = fechaSolicitud;
        this.fechaUso = fechaUso;
        this.aula = aula;
        this.horaDe = horaDe;
        this.horaAsta = horaAsta;
        this.celular = celular;
        this.equipos = equipos;
        this.observaciones = observaciones;
        this.recepcionistaEntrega = recepcionistaEntrega;
        this.recepcionistaRecibe = recepcionistaRecibe;
        this.revisionCompleto = revisionCompleto;
        this.usuario = usuario;
    }

    public int getId() { return id; }
    public String getCarrera() { return carrera; }
    public String getCurso() { return curso; }
    public long getFechaSolicitud() { return fechaSolicitud; }
    public long getFechaUso() { return fechaUso; }
    public String getAula() { return aula; }
    public String getHoraDe() { return horaDe; }
    public String getHoraAsta() { return horaAsta; }
    public String getCelular() { return celular; }
    public List<EquipoModel> getEquipos() { return equipos; }
    public String getObservaciones() { return observaciones; }
    public String getRecepcionistaEntrega() { return recepcionistaEntrega; }
    public String getRecepcionistaRecibe() { return recepcionistaRecibe; }
    public boolean isRevisionCompleto() { return revisionCompleto; }
    public UsuarioModel getUsuario() { return usuario; }
}
