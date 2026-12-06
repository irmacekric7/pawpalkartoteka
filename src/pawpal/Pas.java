package pawpal;

public class Pas {
    private String id;
    private String ime;
    private int dob;
    private String pasmina;
    private String status;
    private String velicina;

    public Pas(){
}
    public Pas(String id,String ime,int dob, String pasmina, String status, String velicina){
        this.id = id;
        this.ime = ime;
        this.dob = dob;
        this.pasmina = pasmina;
        this.status = status;
        this.velicina = velicina;
    }
public String getId() {
        return id;
}
public void setId(String id) {
        this.id = id;
}
public String getIme() {
        return ime;
}
public void setIme(String ime){
        this.ime = ime;
}
public int getDob(){
        return dob;
}
public void getDob(int dob){
        this.dob = dob;
}
public String getPasmina(){
        return pasmina;
}
public void setPasmina(String pasmina){
        this.pasmina = pasmina;
}
public String getStatus(){
        return status;
}
public void setStatus(String status){
        this.status = status;
}
public String getVelicina(){
        return velicina;
    }
public void setVelicina(String velicina){
        this.velicina = velicina;
}
}
