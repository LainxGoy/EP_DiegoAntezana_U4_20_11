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
import com.example.ep_diegoantezana_u4_20_11.network.ApiService;
import com.example.ep_diegoantezana_u4_20_11.network.RetrofitClient;
import com.example.ep_diegoantezana_u4_20_11.utils.NetworkUtils;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private EmpresaAdapter adapter;
    private DBHelper dbHelper;
    private ApiService apiService;
    private List<Empresa> empresasList;
    private Handler mainHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DBHelper(this);
        apiService = RetrofitClient.getInstance().getApiService();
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
            apiService.getAllEmpresas().enqueue(new Callback<List<Empresa>>() {
                @Override
                public void onResponse(Call<List<Empresa>> call, Response<List<Empresa>> response) {
                    Log.d("MainActivity", "Respuesta recibida. Código: " + response.code());
                    if (response.isSuccessful() && response.body() != null) {
                        Log.d("MainActivity", "Empresas recibidas: " + response.body().size());
                        new Thread(new Runnable() {
                            @Override
                            public void run() {
                                int count = 0;
                                for (Empresa empresa : response.body()) {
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
                            }
                        }).start();
                    } else {
                        Log.e("MainActivity", "Error en respuesta: " + response.code() + " - " + response.message());
                        mainHandler.post(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, "Error al cargar: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        });
                        loadFromDatabase();
                    }
                }

                @Override
                public void onFailure(Call<List<Empresa>> call, Throwable t) {
                    Log.e("MainActivity", "Error en llamada API: " + t.getMessage());
                    t.printStackTrace();
                    mainHandler.post(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                    loadFromDatabase();
                }
            });
        } else {
            Log.d("MainActivity", "No hay conexión a internet");
            loadFromDatabase();
        }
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
                    apiService.createEmpresa(empresa).enqueue(new Callback<Empresa>() {
                        @Override
                        public void onResponse(Call<Empresa> call, Response<Empresa> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                new Thread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Empresa created = response.body();
                                        dbHelper.deleteEmpresa(empresa.getIdEmpresa());
                                        created.setPendingSync(false);
                                        dbHelper.insertEmpresa(created);
                                        mainHandler.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                loadFromDatabase();
                                            }
                                        });
                                    }
                                }).start();
                            }
                        }

                        @Override
                        public void onFailure(Call<Empresa> call, Throwable t) {
                        }
                    });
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

    private void updateEmpresa(Empresa empresa) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                empresa.setPendingSync(false);
                dbHelper.updateEmpresa(empresa);

                if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                    apiService.updateEmpresa(empresa.getIdEmpresa(), empresa).enqueue(new Callback<Empresa>() {
                        @Override
                        public void onResponse(Call<Empresa> call, Response<Empresa> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                new Thread(new Runnable() {
                                    @Override
                                    public void run() {
                                        Empresa updated = response.body();
                                        updated.setPendingSync(false);
                                        dbHelper.updateEmpresa(updated);
                                        mainHandler.post(new Runnable() {
                                            @Override
                                            public void run() {
                                                loadFromDatabase();
                                            }
                                        });
                                    }
                                }).start();
                            }
                        }

                        @Override
                        public void onFailure(Call<Empresa> call, Throwable t) {
                        }
                    });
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

    private void deleteEmpresaAction(Empresa empresa) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                dbHelper.deleteEmpresa(empresa.getIdEmpresa());

                if (NetworkUtils.isNetworkAvailable(MainActivity.this)) {
                    apiService.deleteEmpresa(empresa.getIdEmpresa()).enqueue(new Callback<Void>() {
                        @Override
                        public void onResponse(Call<Void> call, Response<Void> response) {
                        }

                        @Override
                        public void onFailure(Call<Void> call, Throwable t) {
                        }
                    });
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
}

