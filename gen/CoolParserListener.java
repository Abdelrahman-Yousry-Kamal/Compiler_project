// Generated from C:/Users/abdoy/IdeaProjects/Compiler_project/src/CoolParser.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link CoolParser}.
 */
public interface CoolParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link CoolParser#program}.
	 * @param ctx the parse tree
	 */
	void enterProgram(CoolParser.ProgramContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#program}.
	 * @param ctx the parse tree
	 */
	void exitProgram(CoolParser.ProgramContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#class_list}.
	 * @param ctx the parse tree
	 */
	void enterClass_list(CoolParser.Class_listContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#class_list}.
	 * @param ctx the parse tree
	 */
	void exitClass_list(CoolParser.Class_listContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#class_def}.
	 * @param ctx the parse tree
	 */
	void enterClass_def(CoolParser.Class_defContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#class_def}.
	 * @param ctx the parse tree
	 */
	void exitClass_def(CoolParser.Class_defContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#feature_list}.
	 * @param ctx the parse tree
	 */
	void enterFeature_list(CoolParser.Feature_listContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#feature_list}.
	 * @param ctx the parse tree
	 */
	void exitFeature_list(CoolParser.Feature_listContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#feature}.
	 * @param ctx the parse tree
	 */
	void enterFeature(CoolParser.FeatureContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#feature}.
	 * @param ctx the parse tree
	 */
	void exitFeature(CoolParser.FeatureContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#formal_list}.
	 * @param ctx the parse tree
	 */
	void enterFormal_list(CoolParser.Formal_listContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#formal_list}.
	 * @param ctx the parse tree
	 */
	void exitFormal_list(CoolParser.Formal_listContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#formal}.
	 * @param ctx the parse tree
	 */
	void enterFormal(CoolParser.FormalContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#formal}.
	 * @param ctx the parse tree
	 */
	void exitFormal(CoolParser.FormalContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExpr(CoolParser.ExprContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExpr(CoolParser.ExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#let_binding}.
	 * @param ctx the parse tree
	 */
	void enterLet_binding(CoolParser.Let_bindingContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#let_binding}.
	 * @param ctx the parse tree
	 */
	void exitLet_binding(CoolParser.Let_bindingContext ctx);
	/**
	 * Enter a parse tree produced by {@link CoolParser#case_branch}.
	 * @param ctx the parse tree
	 */
	void enterCase_branch(CoolParser.Case_branchContext ctx);
	/**
	 * Exit a parse tree produced by {@link CoolParser#case_branch}.
	 * @param ctx the parse tree
	 */
	void exitCase_branch(CoolParser.Case_branchContext ctx);
}