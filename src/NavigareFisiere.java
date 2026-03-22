import java.awt.*;
import java.awt.event.*;
import java.io.File;

import java.util.zip.*;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;


public class NavigareFisiere extends Frame implements ActionListener,ItemListener, MouseListener, WindowListener {
    private final TextField caleaCurenta = new TextField();
    private final java.awt.List listaFisiere = new java.awt.List();
    private final Button butonInapoi, butonPartitii, butonDeschide;

    private final Button butonArhivare, butonDezarhivare;

    private File directorCurent;
    private File[] fisiereCurente;

    public NavigareFisiere() {
        super("File Explorer");

        setBackground(Color.magenta);


        Panel parteaDeSus = new Panel(new BorderLayout(5, 5));
        caleaCurenta.setEditable(false);
        parteaDeSus.add(caleaCurenta, BorderLayout.CENTER);



        Panel butoane = new Panel(new GridLayout(3, 2, 5, 5));
        butonInapoi = new Button("Inapoi");
        butonPartitii = new Button("Partitii");
        butonDeschide = new Button("Deschide");
        butonDeschide.setBackground(Color.pink);
        butonPartitii.setBackground(Color.pink);
        butonInapoi.setBackground(Color.pink);
        butoane.add(butonInapoi);
        butoane.add(butonPartitii);
        butoane.add(butonDeschide);


        butonArhivare=new Button("Arhivare");
        butonDezarhivare=new Button("Dezarhivare");
        butonArhivare.setBackground(Color.pink);
        butonDezarhivare.setBackground(Color.pink);
        butoane.add(butonArhivare);
        butoane.add(butonDezarhivare);

        parteaDeSus.add(butoane, BorderLayout.WEST);



        Panel centru = new Panel(new BorderLayout(5, 5));
        centru.add(listaFisiere, BorderLayout.CENTER);
        listaFisiere.setBackground(Color.magenta);

        add(parteaDeSus, BorderLayout.NORTH);
        add(centru, BorderLayout.CENTER);


        butonInapoi.addActionListener(this);
        butonDeschide.addActionListener(this);
        butonPartitii.addActionListener(this);
        butonArhivare.addActionListener(this);
        butonDezarhivare.addActionListener(this);

        listaFisiere.addItemListener(this);
        listaFisiere.addMouseListener(this);
        addWindowListener(this);

        setSize(600, 460);
        setResizable(false);
        showRoots();
    }

    private void showRoots() {
        File[] radacini = File.listRoots();
        directorCurent = null;

        if (radacini != null)
            fisiereCurente = radacini;
        else
            fisiereCurente = new File[0];

        caleaCurenta.setText("Partitii (radacini)");
        listaFisiere.removeAll();
        caleaCurenta.setBackground(Color.pink);

        if (fisiereCurente.length == 0) {
            listaFisiere.add("Nu exista radacini");
        } else {
            for (File n : fisiereCurente) {
                listaFisiere.add(n.getPath());
            }
        }
    }

    private void listaDirectoare(File director) {
        File[] fisiere = director.listFiles();
        directorCurent = director;

        if (fisiere != null)
            fisiereCurente = fisiere;
        else
            fisiereCurente = new File[0];

        caleaCurenta.setText(director.getPath());
        listaFisiere.removeAll();

        if (fisiereCurente.length == 0)
            listaFisiere.add("Gol");
        else {
            for (File m : fisiereCurente) {
                String nume = m.getName();
                if (nume == null || nume.isEmpty())
                    nume = m.getPath();
                if (m.isDirectory())
                    nume += File.separator; // pun / pentru directoare
                listaFisiere.add(nume);
            }
        }
    }

    public void actionPerformed(ActionEvent e) {
        Object eveniment = e.getSource();

        if (eveniment == butonPartitii)
            showRoots();
        else if (eveniment == butonInapoi) {
            if (directorCurent == null) {
                showRoots();
            } else {
                File parinte = directorCurent.getParentFile();
                if (parinte != null)
                    listaDirectoare(parinte);
                else
                    showRoots();
            }
        } else if (butonDeschide == eveniment) {
            int nr = listaFisiere.getSelectedIndex();
            if (nr < 0 || fisiereCurente == null || nr >= fisiereCurente.length)
                return;
            File selectat = fisiereCurente[nr];
            if (selectat.isDirectory()||selectat.getParent() == null)
                listaDirectoare(selectat);
        }else if(eveniment==butonArhivare){
            int nr=listaFisiere.getSelectedIndex();
            if(nr<0||fisiereCurente==null||nr>=fisiereCurente.length)
                return;
            File selectat=fisiereCurente[nr];
             arhiveaza(selectat);

             //reimprospatarea listei

            if(selectat.getParentFile()!=null){
                listaDirectoare(selectat.getParentFile());
            }else{
                showRoots();
            }
        }else if(eveniment==butonDezarhivare){
            int nr=listaFisiere.getSelectedIndex();
            if(nr<0||fisiereCurente==null||nr>=fisiereCurente.length)
                return;
            File selectat=fisiereCurente[nr];
            dezarhiveaza(selectat);
        }
    }

    private void arhiveaza(File sursa){
        String numeZip;
        if (sursa.getParent() == null) { //daca e pe partitie
            String userFolder = System.getProperty("user.home"); // folderul utilizatorului
            String driveName = sursa.getPath().replaceAll("[:\\\\]", ""); // elimina : si \
            File destinatie = new File(userFolder, driveName + ".zip");
            numeZip = destinatie.getAbsolutePath();
        } else {
            numeZip = new File(sursa.getParent(), sursa.getName() + ".zip").getAbsolutePath();
        }

        try(FileOutputStream fos=new FileOutputStream(numeZip);
        ZipOutputStream zipOut=new ZipOutputStream(fos)) {

            if(sursa.isDirectory()){
                zipFolder(sursa,sursa.getName(),zipOut);
            }else{
                zipFile(sursa,zipOut);
            }
            arataMesaj("ZIP salvat la:\n" + numeZip);
        }catch(IOException e){
            e.printStackTrace();
        }
    }

    private void zipFile(File file, ZipOutputStream zipOut)throws IOException{
        try(FileInputStream fis= new FileInputStream(file)){
            ZipEntry entry=new ZipEntry(file.getName());
            zipOut.putNextEntry(entry);

            byte[] buffer=new byte[1024];
            int nBytes;
            while((nBytes= fis.read(buffer))>0){
                zipOut.write(buffer,0,nBytes);
            }
        }
    }

    private void zipFolder(File folder, String parent, ZipOutputStream zipOut)throws IOException{
        for(File file: folder.listFiles()){
            if(file.isDirectory()){
                zipFolder(file,parent+"/"+file.getName(),zipOut);
            }else{
                try(FileInputStream fis=new FileInputStream(file)){
                    ZipEntry entry=new ZipEntry(parent+"/"+file.getName());
                    zipOut.putNextEntry(entry);

                    byte[] buffer=new byte[1024];
                    int nBytes;
                    while((nBytes=fis.read(buffer))>0){
                        zipOut.write(buffer,0,nBytes);
                    }
                }
            }
        }
    }


    private void dezarhiveaza(File zipFisier){
        if(!zipFisier.getName().toLowerCase().endsWith(".zip")){
            System.out.println("Selecteaza un fisier ZIP.");
            return;
        }
        boolean dezarhivareOk = false;
        try(FileInputStream fis=new FileInputStream(zipFisier);
        ZipInputStream zis=new ZipInputStream(fis)){
            ZipEntry entry;
            while((entry=zis.getNextEntry())!=null){
                File outFile=new File(zipFisier.getParent(),entry.getName());
                //cream fisierele extrase pe disk
                if(entry.isDirectory()){
                    outFile.mkdirs();
                    continue;
                }
                else{
                    outFile.getParentFile().mkdirs();
                }

                try(FileOutputStream fos=new FileOutputStream(outFile)){
                    byte[] buffer=new byte[1024];
                    int len;
                    while((len=zis.read(buffer))>0){
                        fos.write(buffer,0,len);
                    }
                }
            }
            dezarhivareOk = true;
            arataMesaj("Dezarhivat la:\n" + zipFisier.getParent());


        }catch(IOException e){
            e.printStackTrace();
        }
        if(dezarhivareOk){
            if(zipFisier.delete()){
                System.out.println("ZIP sters cu succes.");
            } else {
                System.out.println("Nu s-a putut sterge ZIP-ul.");
            }
            listaDirectoare(zipFisier.getParentFile()); // refresh lista
        }
    }
    private void arataMesaj(String text) {
        Dialog dialog = new Dialog(this, "Info", true);
        dialog.setLayout(new FlowLayout());
        dialog.add(new Label(text));

        Button ok = new Button("OK");
        dialog.add(ok);

        ok.addActionListener(e -> dialog.dispose());  // inchide fereastra

        dialog.setSize(300, 120);
        dialog.setLocationRelativeTo(this); //ca sa apara centrat fata de fereastra principala
        dialog.setVisible(true);
    }
    private void vizualizeazaZip(File zipFile) {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            Dialog d = new Dialog(this, "Conținut ZIP", true); //true->blochez ferestra principala pana o inchid
            d.setLayout(new BorderLayout());
            java.awt.List list = new java.awt.List();

            while ((entry = zis.getNextEntry()) != null) {
                list.add(entry.getName());
            }

            d.add(list, BorderLayout.CENTER);
            d.setSize(300, 400);

            d.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosing(WindowEvent e) {
                    d.dispose();
                }
            });
            d.setResizable(false);
            d.setVisible(true);

        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }
    public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
            int nr = listaFisiere.getSelectedIndex();
            if (nr < 0 || fisiereCurente == null || nr >= fisiereCurente.length)
                return;
            File curent = fisiereCurente[nr];
            if (curent.isDirectory())
                listaDirectoare(curent);
            else if (curent.getName().endsWith(".zip")) {
                vizualizeazaZip(curent);
            }

        }
    }
    public void itemStateChanged(ItemEvent e) {}
    public void mousePressed(MouseEvent e) {}
    public void mouseReleased(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

    public void windowOpened(WindowEvent e) {}
    public void windowClosing(WindowEvent e) { System.exit(0); }
    public void windowClosed(WindowEvent e) {}
    public void windowIconified(WindowEvent e) {}
    public void windowDeiconified(WindowEvent e) {}
    public void windowActivated(WindowEvent e) {}
    public void windowDeactivated(WindowEvent e) {}

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            NavigareFisiere fe = new NavigareFisiere();
            fe.setVisible(true);
        });
    }
}
