package actions;

import java.awt.event.ActionEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;

import fenetres.create;
import fenetres.proprieteFichierAnalyse;

public class actNodeFichier extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Modifier les paramètres de l'évaluation" );
        putValue( Action.SMALL_ICON, new ImageIcon(create.class.getResource("/resources/nodeFichiermini.png")) );
        putValue( Action.LARGE_ICON_KEY, new ImageIcon(create.class.getResource("/resources/nodeFichier.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Modifier les paramètres de l'évaluation" );

    }
	@Override
	public void actionPerformed(ActionEvent e) {
		if(calc.commandes.fichierAnalyseValide) {
			proprieteFichierAnalyse.getInstance();
		}else {
			JOptionPane.showMessageDialog(null, "Le fichier chargé n'est pas valide.", "Avertissement", JOptionPane.WARNING_MESSAGE);
		}

	}

}
