export function validarCorreo(correo) {
  if (!correo || !correo.trim()) return 'El correo es obligatorio.';
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(correo.trim())) {
    return 'El correo no tiene un formato válido.';
  }
  return '';
}

export function validarContrasenaReglas(contrasena) {
  return {
    longitud: (contrasena || '').length >= 8,
    mayuscula: /[A-Z]/.test(contrasena || ''),
    numero: /[0-9]/.test(contrasena || ''),
    especial: /[^A-Za-z0-9]/.test(contrasena || ''),
  };
}

export function validarContrasena(contrasena) {
  if (!contrasena) return 'La contraseña es obligatoria.';
  const r = validarContrasenaReglas(contrasena);
  if (!r.longitud || !r.mayuscula || !r.numero || !r.especial) {
    return 'Debe tener al menos 8 caracteres, una mayúscula, un número y un carácter especial.';
  }
  return '';
}

export function validarTelefono(telefono) {
  if (!telefono || !telefono.trim()) return 'El teléfono es obligatorio.';
  if (!/^\+[0-9]{10,15}$/.test(telefono.trim())) {
    return 'Usa formato internacional, por ejemplo +525512345678.';
  }
  return '';
}