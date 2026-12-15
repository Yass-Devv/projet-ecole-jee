package com.s4m.jee.ecole.dao;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Construit un bean a partir de la ligne courante d'un {@link ResultSet}.
 *
 * @param <T> type du bean
 */
@FunctionalInterface
interface MappeurLigne<T> {

	/**
	 * Lit la ligne courante.
	 *
	 * @param rs resultat positionne sur une ligne
	 * @return le bean correspondant
	 * @throws SQLException si une colonne est illisible
	 */
	T lire(ResultSet rs) throws SQLException;
}
