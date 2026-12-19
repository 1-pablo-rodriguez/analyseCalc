package actions;

import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;

import baseEvaluation.creerNouvelleEvaluation;
import baseEvaluation.recupeNodeBaseEvaluations;
import calc.commandes;
import xml.node;




public class actSaveEvaluation extends AbstractAction{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	{
        putValue( Action.NAME, "Enregister l'évaluation" );
        putValue( Action.SMALL_ICON, new ImageIcon( getClass().getResource("/resources/saveEvaluationmini.png")) );
        putValue( Action.MNEMONIC_KEY, KeyEvent.VK_S );
        putValue( Action.SHORT_DESCRIPTION, "Enregistrer l'évaluation dans la base des évaluations. (CTRL+S)" );
        putValue( Action.ACCELERATOR_KEY, KeyStroke.getKeyStroke(KeyEvent.VK_S, KeyEvent.CTRL_DOWN_MASK ) ); 
    }
	@Override
	public void actionPerformed(ActionEvent e) {

		if(!commandes.sujet.isVide()) {
			if (commandes.evaluationChargeEnMemoire != null) {
				new creerNouvelleEvaluation(commandes.evaluationChargeEnMemoire);
				new recupeNodeBaseEvaluations();
			}else {
				// n'a pas été chargé depuis la base de données.
				String name = "Nouvelle évaluation";
				name = JOptionPane.showInputDialog(null,"Donner un nom à cette évaluation ?",name);
				if (name != null && !name.isBlank()) {
					new creerNouvelleEvaluation(new node(), name, false,false);
					if (commandes.evaluationChargeEnMemoire != null) {
						commandes.IndexEvaluationCharger=0;
						commandes.NameEvaluationCharger=name;
						new recupeNodeBaseEvaluations();
					}
				}else {
					JOptionPane.showMessageDialog(null,"L'évaluation encours n'a pas été enregistrée\ndans la base des évaluations.");
				}
			}
		}
	 }
}
