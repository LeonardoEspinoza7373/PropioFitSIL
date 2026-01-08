import { useState, useEffect } from "react";
import { useTheme } from "../context/ThemeContext";
import { obtenerEjercicios } from "../fitsilServices/FitApiEjercicios";
import EjerciciosLista from "../ejercicios/EjerciciosLista";
import EjercicioDetalle from "../ejercicios/EjercicioDetalle";
import "../ejercicios/ejercicios.css";

function FitSILApp() {
  const { darkMode } = useTheme();
  const [ejercicios, setEjercicios] = useState([]);
  const [seleccionado, setSeleccionado] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    cargarEjercicios();
  }, []);

  const cargarEjercicios = async () => {
    try {
      setLoading(true);
      const data = await obtenerEjercicios();
      setEjercicios(data);
      setError(null);
    } catch (err) {
      console.error("Error:", err);
      setError("No se pudieron cargar los ejercicios");
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <p className="loading-message">Cargando ejercicios...</p>;
  }

  if (error) {
    return (
      <div className="error-message">
        <p>❌ {error}</p>
        <button onClick={cargarEjercicios}>Reintentar</button>
      </div>
    );
  }

  return (
    <div className={`app-container ${darkMode ? "dark" : ""}`}>
      {!seleccionado ? (
        <EjerciciosLista ejercicios={ejercicios} onSelect={setSeleccionado} />
      ) : (
        <EjercicioDetalle
          ejercicio={seleccionado}
          onBack={() => setSeleccionado(null)}
        />
      )}
    </div>
  );
}

export default FitSILApp;
