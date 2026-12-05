package menu;

import javax.swing.ImageIcon;
import javax.swing.JMenu;

import actions.actEvalueFalse;
import actions.actEvalueTrue;
import fenetres.create;



public class mnEvaluer {
	public static JMenu menu(){
		JMenu mnEvaluer = new JMenu("Evaluer");
		mnEvaluer.setIcon( new ImageIcon(create.class.getResource("/resources/evaluermini.png")));
		mnEvaluer.add(new actEvalueTrue());
		mnEvaluer.add(new actEvalueFalse());
		return mnEvaluer;
	}
}
