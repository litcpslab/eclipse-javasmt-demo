package sovler.handlers;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.ui.IWorkbenchWindow;
import org.eclipse.ui.handlers.HandlerUtil;
import org.sosy_lab.common.configuration.InvalidConfigurationException;
import org.sosy_lab.java_smt.SolverContextFactory;
import org.sosy_lab.java_smt.api.BooleanFormula;
import org.sosy_lab.java_smt.api.FormulaManager;
import org.sosy_lab.java_smt.api.IntegerFormulaManager;
import org.sosy_lab.java_smt.api.NumeralFormula.IntegerFormula;
import org.sosy_lab.java_smt.api.ProverEnvironment;
import org.sosy_lab.java_smt.api.SolverContext;
import org.sosy_lab.java_smt.api.SolverContext.ProverOptions;
import org.sosy_lab.java_smt.api.SolverException;
import org.eclipse.jface.dialogs.MessageDialog;

public class SampleHandler extends AbstractHandler {

	@Override
	public Object execute(ExecutionEvent event) throws ExecutionException {
		IWorkbenchWindow window = HandlerUtil.getActiveWorkbenchWindowChecked(event);
		String result = "";
		try {
			result = javaSMTZ3Test();
		} catch (InvalidConfigurationException | InterruptedException | SolverException e) {
			e.printStackTrace();
		}
		if (result.isEmpty()) {
			result = "Error in the Java SMT library";
		}
		MessageDialog.openInformation(
				window.getShell(),
				"Sovler",
				result);
		return null;
	}
	
	
	
	public static String javaSMTZ3Test() throws InvalidConfigurationException, InterruptedException, SolverException {
		try (SolverContext context = SolverContextFactory.createSolverContext(SolverContextFactory.Solvers.Z3)) {

			FormulaManager fmgr = context.getFormulaManager();
			IntegerFormulaManager imgr = fmgr.getIntegerFormulaManager();

			IntegerFormula x = imgr.makeVariable("x");

			// Constraints: x > 0 and x < 10
			BooleanFormula constraint1 = imgr.greaterThan(x, imgr.makeNumber(0));
			BooleanFormula constraint2 = imgr.lessThan(x, imgr.makeNumber(10));
			BooleanFormula allConstraints = fmgr.getBooleanFormulaManager().and(constraint1, constraint2);

			try (ProverEnvironment prover = context
					.newProverEnvironment(ProverOptions.GENERATE_MODELS)) {
				prover.addConstraint(allConstraints);
				boolean isSat = !prover.isUnsat();
				String result = "Satisfiable? " + isSat;

				if (isSat) {
					result += "\n Model: " + prover.getModel();
				}
				return result;
			}
		}
	}
	
}
