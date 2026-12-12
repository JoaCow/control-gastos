interface PaginacionProps {
  /** Página actual, empezando en 0 (como la API). */
  pagina: number
  totalPaginas: number
  totalElementos: number
  /** Cómo se llaman los elementos, en plural: "movimientos". */
  nombrePlural: string
  onCambiar: (pagina: number) => void
}

/** ‹ Anterior · Página 2 de 5 · Siguiente › — usa los datos de paginación que calcula el backend. */
export function Paginacion({ pagina, totalPaginas, totalElementos, nombrePlural, onCambiar }: PaginacionProps) {
  if (totalPaginas <= 1) {
    return (
      <p className="paginacion__total">
        {totalElementos} {nombrePlural}
      </p>
    )
  }

  return (
    <nav className="paginacion" aria-label="Páginas">
      <button type="button" className="boton boton--chico" disabled={pagina === 0} onClick={() => onCambiar(pagina - 1)}>
        ‹ Anterior
      </button>
      <span className="paginacion__estado">
        Página {pagina + 1} de {totalPaginas} · {totalElementos} {nombrePlural}
      </span>
      <button
        type="button"
        className="boton boton--chico"
        disabled={pagina + 1 >= totalPaginas}
        onClick={() => onCambiar(pagina + 1)}
      >
        Siguiente ›
      </button>
    </nav>
  )
}
