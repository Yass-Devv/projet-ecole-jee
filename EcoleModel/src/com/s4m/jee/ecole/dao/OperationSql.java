package com.s4m.jee.ecole.dao;

import java.sql.Connection;
import java.sql.SQLException;

/** Suite de requetes executees dans une meme transaction (voir {@link RequeteSql#transaction}). */
@FunctionalInterface
interface OperationSql {

	/**
	 * Execute les requetes.
	 *
	 * @param con connexion de la transaction (auto-commit desactive)
	 * @return resultat de l'operation ; une valeur negative annule la transaction
	 * @throws SQLException en cas d'erreur SQL (la transaction est annulee)
	 */
	int executer(Connection con) throws SQLException;
}
