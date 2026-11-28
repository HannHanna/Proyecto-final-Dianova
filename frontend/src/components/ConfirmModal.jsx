export default function ConfirmModal({
  abierto,
  titulo = 'Confirmar acción',
  mensaje,
  textoConfirmar = 'Confirmar',
  onConfirmar,
  onCancelar,
  cargando = false,
}) {
  if (!abierto) return null;

  return (
    <div className="modal-fondo" role="dialog" aria-modal="true">
      <div className="modal-caja">
        <h3 style={{ marginTop: 0, marginBottom: '0.5rem' }}>{titulo}</h3>
        <p style={{ marginTop: 0, color: 'var(--texto-muted)', fontSize: '0.95rem' }}>
          {mensaje}
        </p>
        <div className="acciones-fila" style={{ justifyContent: 'flex-end', marginTop: '1.25rem' }}>
          <button type="button" className="btn-secundario" onClick={onCancelar} disabled={cargando}>
            Cancelar
          </button>
          <button type="button" className="btn-primario" onClick={onConfirmar} disabled={cargando}>
            {cargando ? 'Procesando...' : textoConfirmar}
          </button>
        </div>
      </div>
    </div>
  );
}