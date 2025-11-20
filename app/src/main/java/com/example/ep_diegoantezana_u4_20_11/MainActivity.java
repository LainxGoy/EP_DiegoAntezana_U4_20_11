package com.example.ep_diegoantezana_u4_20_11;

import android.content.DialogInterface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.ep_diegoantezana_u4_20_11.data.database.DBHelper;
import com.example.ep_diegoantezana_u4_20_11.data.model.Empresa;
import com.example.ep_diegoantezana_u4_20_11.utils.NetworkUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.lang.reflect.Type;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String BASE_URL = "http://apijobs.somee.com/api/";
    private RecyclerView recyclerView;
    private EmpresaAdapter adapter;
    private DBHelper dbHelper;
    private List<Empresa> empresasList;
    private Handler mainHandler;
    private Gson gson;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        gson = new Gson();
        mainHandler = new Handler(Looper.getMainLooper());
        empresasList = new ArrayList<>();

        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new EmpresaAdapter(empresasList, this);
        recyclerView.setAdapter(adapter);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showEmpresaDialog(null);
            }
        });

        loadFromDatabase();
        loadFromAPI();
    }

    private void loadFromAPI() {
        if (NetworkUtils.isNetworkAvailable(this)) {
            Log.d("MainActivity", "Cargando datos de la API...");
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        List<Empresa> empresas = getAllEmpresasFromAPI();
                        if (empresas != null) {
                            Log.d("MainActivity", "Empresas recibidas: " + empresas.size());
                            int count = 0;
                            for (Empresa empresa : empresas) {
                                empresa.setPendingSync(false);
                                empresa.setDeleted(false);
                                dbHelper.insertEmpresa(empresa);
                                count++;
                                Log.d("MainActivity", "Empresa guardada: " + empresa.getNombre());
                            }
                            Log.d("MainActivity", "Total empresas guardadas: " + count);
                            mainHandler.post(new Runnable() {
                                @Override
                                public void run() {
                                    loadFromDatabase();
                                }
                            });
                        } else {
                            loadFromDatabase();
                        }
                    } catch (Exception e) {
                        Log.e("MainActivity", "Error en llamada API: " + e.getMessage());
                        e.printStackTrace();
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, "Error de conexión: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                            }
                        });
                        loadFromDatabase();
                    }
                }
            }).start();
        } else {
            Log.d("MainActivity", "No hay conexión a internet");
            loadFromDatabase();
        }
    }

    private List<Empresa> getAllEmpresasFromAPI() {
        try {
            URL url = new URL(BASE_URL + "Empresas");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            Log.d("MainActivity", "Respuesta recibida. Código: " + responseCode);

            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                Type listType = new TypeToken<List<Empresa>>(){}.getType();
                return gson.fromJson(response.toString(), listType);
            }
            connection.disconnect();
        } catch (Exception e) {
            Log.e("MainActivity", "Error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    private void loadFromDatabase() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Empresa> empresas = dbHelper.getAllEmpresas();
                Log.d("MainActivity", "Empresas en BD: " + empresas.size());
                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        empresasList.clear();
                        empresasList.addAll(empresas);
                        adapter.notifyDataSetChanged();
                        Log.d("MainActivity", "Lista actualizada con " + empresasList.size() + " empresas");
                        if (empresasList.isEmpty()) {
                            Toast.makeText(MainActivity.this, "No hay empresas en la base de datos", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        }).start();
    }

    private void showEmpresaDialog(final Empresa empresa) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_empresa, null);
        builder.setView(view);

        final EditText etNombre = view.findViewById(R.id.etNombre);
        final EditText etTelefonos = view.findViewById(R.id.etTelefonos);
        final EditText etDomicilio = view.findViewById(R.id.etDomicilio);
        final EditText etObservaciones = view.findViewById(R.id.etObservaciones);
        final EditText etContacto = view.findViewById(R.id.etContacto);
        final EditText etAbreviatura = view.findViewById(R.id.etAbreviatura);

        if (empresa != null) {
            etNombre.setText(empresa.getNombre());
            etTelefonos.setText(empresa.getTelefonos());
            etDomicilio.setText(empresa.getDomicilio());
            etObservaciones.setText(empresa.getObservaciones());
            etContacto.setText(empresa.getContacto());
            etAbreviatura.setText(empresa.getAbreviatura());
            builder.setTitle("Editar Empresa");
        } else {
            builder.setTitle("Nueva Empresa");
        }

        builder.setPositiveButton("Guardar", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String nombre = etNombre.getText().toString().trim();
                String telefonos = etTelefonos.getText().toString().trim();
                String domicilio = etDomicilio.getText().toString().trim();
                String observaciones = etObservaciones.getText().toString().trim();
                String contacto = etContacto.getText().toString().trim();
                String abreviatura = etAbreviatura.getText().toString().trim();

                if (nombre.isEmpty() || telefonos.isEmpty() || domicilio.isEmpty() ||
                    observaciones.isEmpty() || contacto.isEmpty() || abreviatura.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Todos los campos son requeridos", Toast.LENGTH_SHORT).show();
                    return;
                }

                Empresa nuevaEmpresa = new Empresa();
                nuevaEmpresa.setNombre(nombre);
                nuevaEmpresa.setTelefonos(telefonos);
                nuevaEmpresa.setDomicilio(domicilio);
                nuevaEmpresa.setObservaciones(observaciones);
                nuevaEmpresa.setContacto(contacto);
                nuevaEmpresa.setAbreviatura(abreviatura);

                if (empresa != null) {
                    nuevaEmpresa.setIdEmpresa(empresa.getIdEmpresa());
                    updateEmpresa(nuevaEmpresa);
                } else {
                    createEmpresa(nuevaEmpresa);
                }
            }
        });

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    public void editEmpresa(Empresa empresa) {
        showEmpresaDialog(empresa);
    }

    public void deleteEmpresa(Empresa empresa) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar Empresa")
                .setMessage("¿Está seguro de eliminar esta empresa?")
                .setPositiveButton("Eliminar", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        deleteEmpresaAction(empresa);
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void createEmpresa(Empresa empresa) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                empresa.setPendingSync(false);
                long id = dbHelper.insertEmpresa(empresa);
                empresa.setIdEmpresa((int) id);

                if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                    Empresa created = createEmpresaInAPI(empresa);
                    if (created != null) {
                        dbHelper.deleteEmpresa(empresa.getIdEmpresa());
                        created.setPendingSync(false);
                        dbHelper.insertEmpresa(created);
                    }
                }

                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "Empresa creada", Toast.LENGTH_SHORT).show();
                        loadFromDatabase();
                    }
                });
            }
        }).start();
    }

    private Empresa createEmpresaInAPI(Empresa empresa) {
        try {
            URL url = new URL(BASE_URL + "Empresas");
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("POST");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            String json = gson.toJson(empresa);
            OutputStream os = connection.getOutputStream();
            os.write(json.getBytes("UTF-8"));
            os.close();

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK || responseCode == HttpURLConnection.HTTP_CREATED) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                connection.disconnect();
                return gson.fromJson(response.toString(), Empresa.class);
            }
            connection.disconnect();
        } catch (Exception e) {
            Log.e("MainActivity", "Error al crear: " + e.getMessage());
        }
        return null;
    }

    private void updateEmpresa(Empresa empresa) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                empresa.setPendingSync(false);
                dbHelper.updateEmpresa(empresa);

                if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                    Empresa updated = updateEmpresaInAPI(empresa);
                    if (updated != null) {
                        updated.setPendingSync(false);
                        dbHelper.updateEmpresa(updated);
                    }
                }

                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "Empresa actualizada", Toast.LENGTH_SHORT).show();
                        loadFromDatabase();
                    }
                });
            }
        }).start();
    }

    private Empresa updateEmpresaInAPI(Empresa empresa) {
        try {
            URL url = new URL(BASE_URL + "Empresas/" + empresa.getIdEmpresa());
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("PUT");
            connection.setRequestProperty("Content-Type", "application/json");
            connection.setDoOutput(true);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            String json = gson.toJson(empresa);
            OutputStream os = connection.getOutputStream();
            os.write(json.getBytes("UTF-8"));
            os.close();

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                connection.disconnect();
                return gson.fromJson(response.toString(), Empresa.class);
            }
            connection.disconnect();
        } catch (Exception e) {
            Log.e("MainActivity", "Error al actualizar: " + e.getMessage());
        }
        return null;
    }

    private void deleteEmpresaAction(Empresa empresa) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                dbHelper.deleteEmpresa(empresa.getIdEmpresa());

                if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                    deleteEmpresaFromAPI(empresa.getIdEmpresa());
                }

                mainHandler.post(new Runnable() {
                    @Override
                    public void run() {
                        Toast.makeText(MainActivity.this, "Empresa eliminada", Toast.LENGTH_SHORT).show();
                        loadFromDatabase();
                    }
                });
            }
        }).start();
    }

    private void deleteEmpresaFromAPI(int id) {
        try {
            URL url = new URL(BASE_URL + "Empresas/" + id);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("DELETE");
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            connection.disconnect();
        } catch (Exception e) {
            Log.e("MainActivity", "Error al eliminar: " + e.getMessage());
        }
    }
}

