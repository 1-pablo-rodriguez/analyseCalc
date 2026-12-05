package actions;

import java.awt.event.ActionEvent;
import java.text.ParseException;

import javax.swing.AbstractAction;
import javax.swing.Action;
import javax.swing.ImageIcon;

import baseEvaluation.recupeNodeBaseEvaluations;
import fenetres.baseDonneesEvaluations;
import xml.node;

public class actOpenBaseEvaluation extends AbstractAction{
	{
        putValue( Action.NAME, "Charger une évaluation" );
        putValue( Action.SMALL_ICON, new ImageIcon(fenetres.create.class.getResource("/resources/BaseEvaluationsmini.png")) );
        putValue( Action.SHORT_DESCRIPTION, "Charger une évaluation" );
    }
	private static final long serialVersionUID = 1L;

	@Override
	public void actionPerformed(ActionEvent e) {
		new recupeNodeBaseEvaluations();
		if(calc.commandes.evaluationsBase!=null) {
			baseDonneesEvaluations.getInstance();
		}else {
			creationNewNodeBaseEvaluation();
			baseDonneesEvaluations.getInstance();
		}
	}
	

	/**
	 * Création d'un nouveau node evaluationBase.<br>
	 */
	private void creationNewNodeBaseEvaluation() {
		calc.commandes.evaluationsBase = new node();
		calc.commandes.evaluationsBase.setNameNode("evaluations");
		try {
			calc.commandes.evaluationsBase.getAttributs().put("date", calcul.formatDateWriter.dateTodayLibreOffice());
		} catch (ParseException e) {
			e.printStackTrace();
		}
		
	}
	
}
