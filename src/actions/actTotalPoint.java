package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import calcul.calculNombrePointEvaluation;
import fenetres.create;

public class actTotalPoint extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Points par feuille et par cellule" );
        putValue( Action.SHORT_DESCRIPTION, "Points possibles par feuille, par cellule et pour l’exercice" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/totalpointmini.png")) );
        putValue( Action.LARGE_ICON_KEY, new ImageIcon(create.class.getResource("/resources/totalpoint.png")) ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {
		fenetres.create.getTextNodeSelect().afficheListeDesPointsDansToutExercice(calculNombrePointEvaluation.calculPointDansToutExercice());
	}

}
