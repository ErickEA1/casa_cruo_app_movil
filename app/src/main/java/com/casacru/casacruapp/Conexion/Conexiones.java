package com.casacru.casacruapp.Conexion;

import android.os.StrictMode;

import com.casacru.casacruapp.Dialog.DialogError;

import java.sql.Connection;
import java.sql.DriverManager;

public class Conexiones {


    public Connection conexion(String IP, String PUERTO, String BD, String USUARIO, String PASSWORD) {
        Connection conexion2 = null;
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            Class.forName("net.sourceforge.jtds.jdbc.Driver").newInstance();
            conexion2 = DriverManager.getConnection("jdbc:jtds:sqlserver://" + IP + ":" + PUERTO + ";databaseName=" +BD + ";user="+USUARIO+";password=" + PASSWORD + ";");
        } catch (Exception e) {

        }
        return conexion2;
    }

    public Connection conexionInventarios(String IP, String PUERTO, String BD, String USUARIO, String PASSWORD) {
        Connection conexion2 = null;
        try {
            StrictMode.ThreadPolicy policy = new StrictMode.ThreadPolicy.Builder().permitAll().build();
            StrictMode.setThreadPolicy(policy);
            Class.forName("net.sourceforge.jtds.jdbc.Driver").newInstance();
            conexion2 = DriverManager.getConnection("jdbc:jtds:sqlserver://" + IP + ":" + PUERTO + ";databaseName=Inventarios;user="+USUARIO+";password=" + PASSWORD + ";");
        } catch (Exception e) {

        }
        return conexion2;
    }

}
