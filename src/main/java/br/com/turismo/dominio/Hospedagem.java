package br.com.turismo.dominio;

public class Hospedagem {

    private final int id;
    private int pacoteId;
    private String hotel;
    private String categoria;
    private String tipoQuarto;
    private int diarias;
    private boolean cafeDaManha;
    private double precoDiaria;

    public Hospedagem(int id, String hotel, String categoria, String tipoQuarto, int diarias,
                      boolean cafeDaManha, double precoDiaria) {
        this.id = id;
        this.hotel = hotel;
        this.categoria = categoria;
        this.tipoQuarto = tipoQuarto;
        this.diarias = diarias;
        this.cafeDaManha = cafeDaManha;
        this.precoDiaria = precoDiaria;
    }

    public double custoTotal(int noites) {
        return noites * precoDiaria;
    }

    public int getId() {
        return id;
    }

    public int getPacoteId() {
        return pacoteId;
    }

    public void setPacoteId(int pacoteId) {
        this.pacoteId = pacoteId;
    }

    public String getHotel() {
        return hotel;
    }

    public void setHotel(String hotel) {
        this.hotel = hotel;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getTipoQuarto() {
        return tipoQuarto;
    }

    public void setTipoQuarto(String tipoQuarto) {
        this.tipoQuarto = tipoQuarto;
    }

    public int getDiarias() {
        return diarias;
    }

    public void setDiarias(int diarias) {
        this.diarias = diarias;
    }

    public boolean isCafeDaManha() {
        return cafeDaManha;
    }

    public void setCafeDaManha(boolean cafeDaManha) {
        this.cafeDaManha = cafeDaManha;
    }

    public double getPrecoDiaria() {
        return precoDiaria;
    }

    public void setPrecoDiaria(double precoDiaria) {
        this.precoDiaria = precoDiaria;
    }
}
