<?xml version="1.0" encoding="UTF-8"?>
<model ref="r:36539f52-7ec3-4937-98bf-1fbc1fbe99fc(jetbrains.mps.vcs.platform.mergedriver)">
  <persistence version="9" />
  <attribute name="doNotGenerate" value="false" />
  <languages>
    <use id="774bf8a0-62e5-41e1-af63-f4812e60e48b" name="jetbrains.mps.baseLanguage.checkedDots" version="-1" />
    <use id="fd392034-7849-419d-9071-12563d152375" name="jetbrains.mps.baseLanguage.closures" version="-1" />
    <use id="83888646-71ce-4f1c-9c53-c54016f6ad4f" name="jetbrains.mps.baseLanguage.collections" version="2" />
    <use id="760a0a8c-eabb-4521-8bfd-65db761a9ba3" name="jetbrains.mps.baseLanguage.logging" version="-1" />
    <use id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage" version="12" />
    <use id="f2801650-65d5-424e-bb1b-463a8781b786" name="jetbrains.mps.baseLanguage.javadoc" version="3" />
    <use id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core" version="2" />
    <use id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text" version="0" />
  </languages>
  <imports>
    <import index="unno" ref="r:61e3d524-8c49-4491-b5e3-f6d6e9364527(jetbrains.mps.util)" />
    <import index="4gyo" ref="r:a178d3c3-970e-4352-b61c-4e55abc3bc24(jetbrains.mps.vcs.core.mergedriver)" />
    <import index="4rb9" ref="r:e4939376-be00-4167-9510-67715eca6425(jetbrains.mps.vcs.platform.util)" />
    <import index="wyt6" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.lang(JDK/)" />
    <import index="guwi" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.io(JDK/)" />
    <import index="33ny" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util(JDK/)" />
    <import index="ni5j" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.regex(JDK/)" />
    <import index="dxuu" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:javax.swing(JDK/)" />
    <import index="z60i" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.awt(JDK/)" />
    <import index="hyam" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.awt.event(JDK/)" />
    <import index="gsia" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:javax.swing.event(JDK/)" />
    <import index="zf81" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.net(JDK/)" />
    <import index="18ew" ref="6ed54515-acc8-4d1e-a16c-9fd6cfe951ea/java:jetbrains.mps.util(MPS.Core/)" />
    <import index="3a50" ref="742f6602-5a2f-4313-aa6e-ae1cd4ffdc61/java:jetbrains.mps.ide(MPS.Platform/)" />
    <import index="mhfm" ref="3f233e7f-b8a6-46d2-a57f-795d56775243/java:org.jetbrains.annotations(Annotations/)" />
    <import index="mk8z" ref="742f6602-5a2f-4313-aa6e-ae1cd4ffdc61/java:jetbrains.mps.progress(MPS.Platform/)" />
    <import index="jkm4" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.ui(MPS.IDEA/)" />
    <import index="4nm9" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.project(MPS.IDEA/)" />
    <import index="bd8o" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.application(MPS.IDEA/)" />
    <import index="jlcu" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.vcs(MPS.IDEA/)" />
    <import index="zn9m" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.util(MPS.IDEA/)" />
    <import index="fnpx" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.notification(MPS.IDEA/)" />
    <import index="jlff" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.vfs(MPS.IDEA/)" />
    <import index="ddhc" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.ide(MPS.IDEA/)" />
    <import index="1m72" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.components(MPS.IDEA/)" />
    <import index="xygl" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:com.intellij.openapi.progress(MPS.IDEA/)" />
    <import index="yyf4" ref="8865b7a8-5271-43d3-884c-6fd1d9cfdd34/java:org.jetbrains.mps.openapi.util(MPS.OpenAPI/)" />
    <import index="eoo2" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.nio.file(JDK/)" />
    <import index="dtmf" ref="f57286e3-4e19-4d8d-8045-3900761f6530/java:git4idea.config(jetbrains.mps.git4idea.stubs/)" />
    <import index="wbby" ref="f57286e3-4e19-4d8d-8045-3900761f6530/java:git4idea.crlf(jetbrains.mps.git4idea.stubs/)" />
    <import index="hr4p" ref="f57286e3-4e19-4d8d-8045-3900761f6530/java:git4idea(jetbrains.mps.git4idea.stubs/)" />
    <import index="qv1t" ref="f35cbfcb-ea50-4f20-9d5c-c765fbd8fd3b/java:com.intellij.openapi.vcs.impl.projectlevelman(jetbrains.mps.vcs.idea.stubs/)" />
    <import index="jlcv" ref="f35cbfcb-ea50-4f20-9d5c-c765fbd8fd3b/java:com.intellij.openapi.vcs(jetbrains.mps.vcs.idea.stubs/)" />
    <import index="jlcw" ref="b00f36f0-49b7-456c-8405-740447ebb192/java:com.intellij.openapi.vcs(MPS.IDEA.Modules/)" />
    <import index="i5cy" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.concurrent.atomic(JDK/)" />
    <import index="5zyv" ref="6354ebe7-c22a-4a0f-ac54-50b52ab9b065/java:java.util.concurrent(JDK/)" />
    <import index="j86o" ref="f35cbfcb-ea50-4f20-9d5c-c765fbd8fd3b/java:com.intellij.openapi.vcs.impl(jetbrains.mps.vcs.idea.stubs/)" />
    <import index="mhfn" ref="498d89d2-c2e9-11e2-ad49-6cf049e62fe5/java:org.jetbrains.annotations(MPS.IDEA/)" />
  </imports>
  <registry>
    <language id="f3061a53-9226-4cc5-a443-f952ceaf5816" name="jetbrains.mps.baseLanguage">
      <concept id="1080223426719" name="jetbrains.mps.baseLanguage.structure.OrExpression" flags="nn" index="22lmx$" />
      <concept id="1219920932475" name="jetbrains.mps.baseLanguage.structure.VariableArityType" flags="in" index="8X2XB">
        <child id="1219921048460" name="componentType" index="8Xvag" />
      </concept>
      <concept id="1082485599095" name="jetbrains.mps.baseLanguage.structure.BlockStatement" flags="nn" index="9aQIb">
        <child id="1082485599096" name="statements" index="9aQI4" />
      </concept>
      <concept id="1215693861676" name="jetbrains.mps.baseLanguage.structure.BaseAssignmentExpression" flags="nn" index="d038R">
        <child id="1068498886297" name="rValue" index="37vLTx" />
        <child id="1068498886295" name="lValue" index="37vLTJ" />
      </concept>
      <concept id="1215695189714" name="jetbrains.mps.baseLanguage.structure.PlusAssignmentExpression" flags="nn" index="d57v9" />
      <concept id="4836112446988635817" name="jetbrains.mps.baseLanguage.structure.UndefinedType" flags="in" index="2jxLKc" />
      <concept id="1202948039474" name="jetbrains.mps.baseLanguage.structure.InstanceMethodCallOperation" flags="nn" index="liA8E" />
      <concept id="8118189177080264853" name="jetbrains.mps.baseLanguage.structure.AlternativeType" flags="ig" index="nSUau">
        <child id="8118189177080264854" name="alternative" index="nSUat" />
      </concept>
      <concept id="1465982738277781862" name="jetbrains.mps.baseLanguage.structure.PlaceholderMember" flags="nn" index="2tJIrI" />
      <concept id="1239714755177" name="jetbrains.mps.baseLanguage.structure.AbstractUnaryNumberOperation" flags="nn" index="2$Kvd9">
        <child id="1239714902950" name="expression" index="2$L3a6" />
      </concept>
      <concept id="1173175405605" name="jetbrains.mps.baseLanguage.structure.ArrayAccessExpression" flags="nn" index="AH0OO">
        <child id="1173175577737" name="index" index="AHEQo" />
        <child id="1173175590490" name="array" index="AHHXb" />
      </concept>
      <concept id="1188207840427" name="jetbrains.mps.baseLanguage.structure.AnnotationInstance" flags="nn" index="2AHcQZ">
        <reference id="1188208074048" name="annotation" index="2AI5Lk" />
      </concept>
      <concept id="1188208481402" name="jetbrains.mps.baseLanguage.structure.HasAnnotation" flags="ngI" index="2AJDlI">
        <child id="1188208488637" name="annotation" index="2AJF6D" />
      </concept>
      <concept id="1154032098014" name="jetbrains.mps.baseLanguage.structure.AbstractLoopStatement" flags="nn" index="2LF5Ji">
        <child id="1154032183016" name="body" index="2LFqv$" />
      </concept>
      <concept id="1197027756228" name="jetbrains.mps.baseLanguage.structure.DotExpression" flags="nn" index="2OqwBi">
        <child id="1197027771414" name="operand" index="2Oq$k0" />
        <child id="1197027833540" name="operation" index="2OqNvi" />
      </concept>
      <concept id="1197029447546" name="jetbrains.mps.baseLanguage.structure.FieldReferenceOperation" flags="nn" index="2OwXpG">
        <reference id="1197029500499" name="fieldDeclaration" index="2Oxat5" />
      </concept>
      <concept id="1083245097125" name="jetbrains.mps.baseLanguage.structure.EnumClass" flags="ig" index="Qs71p">
        <child id="1083245396908" name="enumConstant" index="Qtgdg" />
      </concept>
      <concept id="1083245299891" name="jetbrains.mps.baseLanguage.structure.EnumConstantDeclaration" flags="ig" index="QsSxf" />
      <concept id="1083260308424" name="jetbrains.mps.baseLanguage.structure.EnumConstantReference" flags="nn" index="Rm8GO">
        <reference id="1083260308426" name="enumConstantDeclaration" index="Rm8GQ" />
        <reference id="1144432896254" name="enumClass" index="1Px2BO" />
      </concept>
      <concept id="1145552977093" name="jetbrains.mps.baseLanguage.structure.GenericNewExpression" flags="nn" index="2ShNRf">
        <child id="1145553007750" name="creator" index="2ShVmc" />
      </concept>
      <concept id="1070462154015" name="jetbrains.mps.baseLanguage.structure.StaticFieldDeclaration" flags="ig" index="Wx3nA" />
      <concept id="1070475354124" name="jetbrains.mps.baseLanguage.structure.ThisExpression" flags="nn" index="Xjq3P" />
      <concept id="1070475587102" name="jetbrains.mps.baseLanguage.structure.SuperConstructorInvocation" flags="nn" index="XkiVB" />
      <concept id="1070475926800" name="jetbrains.mps.baseLanguage.structure.StringLiteral" flags="nn" index="Xl_RD">
        <property id="1070475926801" name="value" index="Xl_RC" />
      </concept>
      <concept id="4952749571008284462" name="jetbrains.mps.baseLanguage.structure.CatchVariable" flags="ng" index="XOnhg" />
      <concept id="1182160077978" name="jetbrains.mps.baseLanguage.structure.AnonymousClassCreator" flags="nn" index="YeOm9">
        <child id="1182160096073" name="cls" index="YeSDq" />
      </concept>
      <concept id="1081236700938" name="jetbrains.mps.baseLanguage.structure.StaticMethodDeclaration" flags="ig" index="2YIFZL" />
      <concept id="1081236700937" name="jetbrains.mps.baseLanguage.structure.StaticMethodCall" flags="nn" index="2YIFZM">
        <reference id="1144433194310" name="classConcept" index="1Pybhc" />
      </concept>
      <concept id="1164991038168" name="jetbrains.mps.baseLanguage.structure.ThrowStatement" flags="nn" index="YS8fn">
        <child id="1164991057263" name="throwable" index="YScLw" />
      </concept>
      <concept id="1081256982272" name="jetbrains.mps.baseLanguage.structure.InstanceOfExpression" flags="nn" index="2ZW3vV">
        <child id="1081256993305" name="classType" index="2ZW6by" />
        <child id="1081256993304" name="leftExpression" index="2ZW6bz" />
      </concept>
      <concept id="1070533707846" name="jetbrains.mps.baseLanguage.structure.StaticFieldReference" flags="nn" index="10M0yZ">
        <reference id="1144433057691" name="classifier" index="1PxDUh" />
      </concept>
      <concept id="1070534058343" name="jetbrains.mps.baseLanguage.structure.NullLiteral" flags="nn" index="10Nm6u" />
      <concept id="1070534370425" name="jetbrains.mps.baseLanguage.structure.IntegerType" flags="in" index="10Oyi0" />
      <concept id="1070534644030" name="jetbrains.mps.baseLanguage.structure.BooleanType" flags="in" index="10P_77" />
      <concept id="1070534760951" name="jetbrains.mps.baseLanguage.structure.ArrayType" flags="in" index="10Q1$e">
        <child id="1070534760952" name="componentType" index="10Q1$1" />
      </concept>
      <concept id="1070534934090" name="jetbrains.mps.baseLanguage.structure.CastExpression" flags="nn" index="10QFUN">
        <child id="1070534934091" name="type" index="10QFUM" />
        <child id="1070534934092" name="expression" index="10QFUP" />
      </concept>
      <concept id="1068390468200" name="jetbrains.mps.baseLanguage.structure.FieldDeclaration" flags="ig" index="312cEg">
        <property id="1240249534625" name="isVolatile" index="34CwA1" />
      </concept>
      <concept id="1068390468198" name="jetbrains.mps.baseLanguage.structure.ClassConcept" flags="ig" index="312cEu">
        <property id="1075300953594" name="abstractClass" index="1sVAO0" />
        <child id="1165602531693" name="superclass" index="1zkMxy" />
      </concept>
      <concept id="1068431474542" name="jetbrains.mps.baseLanguage.structure.VariableDeclaration" flags="ng" index="33uBYm">
        <property id="1176718929932" name="isFinal" index="3TUv4t" />
        <child id="1068431790190" name="initializer" index="33vP2m" />
      </concept>
      <concept id="1513279640923991009" name="jetbrains.mps.baseLanguage.structure.IGenericClassCreator" flags="ngI" index="366HgL">
        <property id="1513279640906337053" name="inferTypeParams" index="373rjd" />
      </concept>
      <concept id="1109279763828" name="jetbrains.mps.baseLanguage.structure.TypeVariableDeclaration" flags="ng" index="16euLQ">
        <child id="1214996921760" name="bound" index="3ztrMU" />
      </concept>
      <concept id="1109279851642" name="jetbrains.mps.baseLanguage.structure.GenericDeclaration" flags="ng" index="16eOlS">
        <child id="1109279881614" name="typeVariableDeclaration" index="16eVyc" />
      </concept>
      <concept id="1109283449304" name="jetbrains.mps.baseLanguage.structure.TypeVariableReference" flags="in" index="16syzq">
        <reference id="1109283546497" name="typeVariableDeclaration" index="16sUi3" />
      </concept>
      <concept id="1068498886296" name="jetbrains.mps.baseLanguage.structure.VariableReference" flags="nn" index="37vLTw">
        <reference id="1068581517664" name="variableDeclaration" index="3cqZAo" />
      </concept>
      <concept id="1068498886292" name="jetbrains.mps.baseLanguage.structure.ParameterDeclaration" flags="ir" index="37vLTG" />
      <concept id="1068498886294" name="jetbrains.mps.baseLanguage.structure.AssignmentExpression" flags="nn" index="37vLTI" />
      <concept id="1225271177708" name="jetbrains.mps.baseLanguage.structure.StringType" flags="in" index="17QB3L" />
      <concept id="1225271221393" name="jetbrains.mps.baseLanguage.structure.NPENotEqualsExpression" flags="nn" index="17QLQc" />
      <concept id="1225271369338" name="jetbrains.mps.baseLanguage.structure.IsEmptyOperation" flags="nn" index="17RlXB" />
      <concept id="1225271408483" name="jetbrains.mps.baseLanguage.structure.IsNotEmptyOperation" flags="nn" index="17RvpY" />
      <concept id="4972933694980447171" name="jetbrains.mps.baseLanguage.structure.BaseVariableDeclaration" flags="ng" index="19Szcq">
        <child id="5680397130376446158" name="type" index="1tU5fm" />
      </concept>
      <concept id="1068580123132" name="jetbrains.mps.baseLanguage.structure.BaseMethodDeclaration" flags="ng" index="3clF44">
        <property id="4276006055363816570" name="isSynchronized" index="od$2w" />
        <property id="1181808852946" name="isFinal" index="DiZV1" />
        <child id="1164879685961" name="throwsItem" index="Sfmx6" />
        <child id="1068580123133" name="returnType" index="3clF45" />
        <child id="1068580123134" name="parameter" index="3clF46" />
        <child id="1068580123135" name="body" index="3clF47" />
      </concept>
      <concept id="1068580123165" name="jetbrains.mps.baseLanguage.structure.InstanceMethodDeclaration" flags="ig" index="3clFb_">
        <property id="1178608670077" name="isAbstract" index="1EzhhJ" />
      </concept>
      <concept id="1068580123152" name="jetbrains.mps.baseLanguage.structure.EqualsExpression" flags="nn" index="3clFbC" />
      <concept id="1068580123155" name="jetbrains.mps.baseLanguage.structure.ExpressionStatement" flags="nn" index="3clFbF">
        <child id="1068580123156" name="expression" index="3clFbG" />
      </concept>
      <concept id="1068580123157" name="jetbrains.mps.baseLanguage.structure.Statement" flags="nn" index="3clFbH" />
      <concept id="1068580123159" name="jetbrains.mps.baseLanguage.structure.IfStatement" flags="nn" index="3clFbJ">
        <child id="1082485599094" name="ifFalseStatement" index="9aQIa" />
        <child id="1068580123160" name="condition" index="3clFbw" />
        <child id="1068580123161" name="ifTrue" index="3clFbx" />
        <child id="1206060520071" name="elsifClauses" index="3eNLev" />
      </concept>
      <concept id="1068580123136" name="jetbrains.mps.baseLanguage.structure.StatementList" flags="sn" stub="5293379017992965193" index="3clFbS">
        <child id="1068581517665" name="statement" index="3cqZAp" />
      </concept>
      <concept id="1068580123137" name="jetbrains.mps.baseLanguage.structure.BooleanConstant" flags="nn" index="3clFbT">
        <property id="1068580123138" name="value" index="3clFbU" />
      </concept>
      <concept id="1068580123140" name="jetbrains.mps.baseLanguage.structure.ConstructorDeclaration" flags="ig" index="3clFbW" />
      <concept id="1068580320020" name="jetbrains.mps.baseLanguage.structure.IntegerConstant" flags="nn" index="3cmrfG">
        <property id="1068580320021" name="value" index="3cmrfH" />
      </concept>
      <concept id="1068581242875" name="jetbrains.mps.baseLanguage.structure.PlusExpression" flags="nn" index="3cpWs3" />
      <concept id="1068581242878" name="jetbrains.mps.baseLanguage.structure.ReturnStatement" flags="nn" index="3cpWs6">
        <child id="1068581517676" name="expression" index="3cqZAk" />
      </concept>
      <concept id="1068581242864" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclarationStatement" flags="nn" index="3cpWs8">
        <child id="1068581242865" name="localVariableDeclaration" index="3cpWs9" />
      </concept>
      <concept id="1068581242863" name="jetbrains.mps.baseLanguage.structure.LocalVariableDeclaration" flags="nr" index="3cpWsn" />
      <concept id="1068581517677" name="jetbrains.mps.baseLanguage.structure.VoidType" flags="in" index="3cqZAl" />
      <concept id="1206060495898" name="jetbrains.mps.baseLanguage.structure.ElsifClause" flags="ng" index="3eNFk2">
        <child id="1206060619838" name="condition" index="3eO9$A" />
        <child id="1206060644605" name="statementList" index="3eOfB_" />
      </concept>
      <concept id="1079359253375" name="jetbrains.mps.baseLanguage.structure.ParenthesizedExpression" flags="nn" index="1eOMI4">
        <child id="1079359253376" name="expression" index="1eOMHV" />
      </concept>
      <concept id="1081506762703" name="jetbrains.mps.baseLanguage.structure.GreaterThanExpression" flags="nn" index="3eOSWO" />
      <concept id="1081506773034" name="jetbrains.mps.baseLanguage.structure.LessThanExpression" flags="nn" index="3eOVzh" />
      <concept id="1081516740877" name="jetbrains.mps.baseLanguage.structure.NotExpression" flags="nn" index="3fqX7Q">
        <child id="1081516765348" name="expression" index="3fr31v" />
      </concept>
      <concept id="1154542696413" name="jetbrains.mps.baseLanguage.structure.ArrayCreatorWithInitializer" flags="nn" index="3g6Rrh">
        <child id="1154542793668" name="componentType" index="3g7fb8" />
        <child id="1154542803372" name="initValue" index="3g7hyw" />
      </concept>
      <concept id="1160998861373" name="jetbrains.mps.baseLanguage.structure.AssertStatement" flags="nn" index="1gVbGN">
        <child id="1160998896846" name="condition" index="1gVkn0" />
      </concept>
      <concept id="1204053956946" name="jetbrains.mps.baseLanguage.structure.IMethodCall" flags="ngI" index="1ndlxa">
        <reference id="1068499141037" name="baseMethodDeclaration" index="37wK5l" />
        <child id="1068499141038" name="actualArgument" index="37wK5m" />
      </concept>
      <concept id="1212685548494" name="jetbrains.mps.baseLanguage.structure.ClassCreator" flags="nn" index="1pGfFk">
        <child id="1212687122400" name="typeParameter" index="1pMfVU" />
      </concept>
      <concept id="1107461130800" name="jetbrains.mps.baseLanguage.structure.Classifier" flags="ng" index="3pOWGL">
        <property id="521412098689998745" name="nonStatic" index="2bfB8j" />
        <child id="5375687026011219971" name="member" index="jymVt" unordered="true" />
      </concept>
      <concept id="7812454656619025416" name="jetbrains.mps.baseLanguage.structure.MethodDeclaration" flags="ng" index="1rXfSm">
        <property id="8355037393041754995" name="isNative" index="2aFKle" />
      </concept>
      <concept id="7812454656619025412" name="jetbrains.mps.baseLanguage.structure.LocalMethodCall" flags="nn" index="1rXfSq" />
      <concept id="1107535904670" name="jetbrains.mps.baseLanguage.structure.ClassifierType" flags="in" index="3uibUv">
        <reference id="1107535924139" name="classifier" index="3uigEE" />
        <child id="1109201940907" name="parameter" index="11_B2D" />
      </concept>
      <concept id="1081773326031" name="jetbrains.mps.baseLanguage.structure.BinaryOperation" flags="nn" index="3uHJSO">
        <child id="1081773367579" name="rightExpression" index="3uHU7w" />
        <child id="1081773367580" name="leftExpression" index="3uHU7B" />
      </concept>
      <concept id="1214918800624" name="jetbrains.mps.baseLanguage.structure.PostfixIncrementExpression" flags="nn" index="3uNrnE" />
      <concept id="3093926081414150598" name="jetbrains.mps.baseLanguage.structure.MultipleCatchClause" flags="ng" index="3uVAMA">
        <child id="8276990574895933173" name="catchBody" index="1zc67A" />
        <child id="8276990574895933172" name="throwable" index="1zc67B" />
      </concept>
      <concept id="1073239437375" name="jetbrains.mps.baseLanguage.structure.NotEqualsExpression" flags="nn" index="3y3z36" />
      <concept id="1178549954367" name="jetbrains.mps.baseLanguage.structure.IVisible" flags="ngI" index="1B3ioH">
        <child id="1178549979242" name="visibility" index="1B3o_S" />
      </concept>
      <concept id="1144230876926" name="jetbrains.mps.baseLanguage.structure.AbstractForStatement" flags="nn" index="1DupvO">
        <child id="1144230900587" name="variable" index="1Duv9x" />
      </concept>
      <concept id="1144231330558" name="jetbrains.mps.baseLanguage.structure.ForStatement" flags="nn" index="1Dw8fO">
        <child id="1144231399730" name="condition" index="1Dwp0S" />
        <child id="1144231408325" name="iteration" index="1Dwrff" />
      </concept>
      <concept id="5351203823916750322" name="jetbrains.mps.baseLanguage.structure.TryUniversalStatement" flags="nn" index="3J1_TO">
        <child id="8276990574886367510" name="catchClause" index="1zxBo5" />
        <child id="8276990574886367508" name="body" index="1zxBo7" />
      </concept>
      <concept id="1163668896201" name="jetbrains.mps.baseLanguage.structure.TernaryOperatorExpression" flags="nn" index="3K4zz7">
        <child id="1163668914799" name="condition" index="3K4Cdx" />
        <child id="1163668922816" name="ifTrue" index="3K4E3e" />
        <child id="1163668934364" name="ifFalse" index="3K4GZi" />
      </concept>
      <concept id="1082113931046" name="jetbrains.mps.baseLanguage.structure.ContinueStatement" flags="nn" index="3N13vt" />
      <concept id="1208890769693" name="jetbrains.mps.baseLanguage.structure.ArrayLengthOperation" flags="nn" index="1Rwk04" />
      <concept id="6329021646629104954" name="jetbrains.mps.baseLanguage.structure.SingleLineComment" flags="nn" index="3SKdUt">
        <child id="8356039341262087992" name="line" index="1aUNEU" />
      </concept>
      <concept id="1146644602865" name="jetbrains.mps.baseLanguage.structure.PublicVisibility" flags="nn" index="3Tm1VV" />
      <concept id="1146644623116" name="jetbrains.mps.baseLanguage.structure.PrivateVisibility" flags="nn" index="3Tm6S6" />
      <concept id="1146644641414" name="jetbrains.mps.baseLanguage.structure.ProtectedVisibility" flags="nn" index="3Tmbuc" />
      <concept id="1116615150612" name="jetbrains.mps.baseLanguage.structure.ClassifierClassExpression" flags="nn" index="3VsKOn">
        <reference id="1116615189566" name="classifier" index="3VsUkX" />
      </concept>
      <concept id="1080120340718" name="jetbrains.mps.baseLanguage.structure.AndExpression" flags="nn" index="1Wc70l" />
      <concept id="1200397529627" name="jetbrains.mps.baseLanguage.structure.CharConstant" flags="nn" index="1Xhbcc">
        <property id="1200397540847" name="charConstant" index="1XhdNS" />
      </concept>
      <concept id="1170345865475" name="jetbrains.mps.baseLanguage.structure.AnonymousClass" flags="ig" index="1Y3b0j">
        <reference id="1170346070688" name="classifier" index="1Y3XeK" />
      </concept>
    </language>
    <language id="774bf8a0-62e5-41e1-af63-f4812e60e48b" name="jetbrains.mps.baseLanguage.checkedDots">
      <concept id="4079382982702596667" name="jetbrains.mps.baseLanguage.checkedDots.structure.CheckedDotExpression" flags="nn" index="2EnYce" />
    </language>
    <language id="fd392034-7849-419d-9071-12563d152375" name="jetbrains.mps.baseLanguage.closures">
      <concept id="2524418899405758586" name="jetbrains.mps.baseLanguage.closures.structure.InferredClosureParameterDeclaration" flags="ig" index="gl6BB" />
      <concept id="1199569711397" name="jetbrains.mps.baseLanguage.closures.structure.ClosureLiteral" flags="nn" index="1bVj0M">
        <child id="1199569906740" name="parameter" index="1bW2Oz" />
        <child id="1199569916463" name="body" index="1bW5cS" />
      </concept>
    </language>
    <language id="f2801650-65d5-424e-bb1b-463a8781b786" name="jetbrains.mps.baseLanguage.javadoc">
      <concept id="6832197706140896242" name="jetbrains.mps.baseLanguage.javadoc.structure.FieldDocComment" flags="ng" index="z59LJ" />
      <concept id="5085607816302529296" name="jetbrains.mps.baseLanguage.javadoc.structure.IHoldCommentLines" flags="ngI" index="1VezTd">
        <child id="5085607816302529587" name="commentBody" index="1Vez_I" />
      </concept>
    </language>
    <language id="760a0a8c-eabb-4521-8bfd-65db761a9ba3" name="jetbrains.mps.baseLanguage.logging">
      <concept id="2034914114981261497" name="jetbrains.mps.baseLanguage.logging.structure.LogLowLevelStatement" flags="ng" index="RRSsy">
        <property id="2034914114981261751" name="severity" index="RRSoG" />
        <child id="2034914114981261755" name="throwable" index="RRSow" />
        <child id="2034914114981261753" name="message" index="RRSoy" />
      </concept>
    </language>
    <language id="ceab5195-25ea-4f22-9b92-103b95ca8c0c" name="jetbrains.mps.lang.core">
      <concept id="1133920641626" name="jetbrains.mps.lang.core.structure.BaseConcept" flags="ng" index="2VYdi">
        <property id="1193676396447" name="virtualPackage" index="3GE5qa" />
        <child id="5169995583184591170" name="smodelAttribute" index="lGtFl" />
      </concept>
      <concept id="1196978630214" name="jetbrains.mps.lang.core.structure.IResolveInfo" flags="ngI" index="2Lv6Xg">
        <property id="1196978656277" name="resolveInfo" index="2Lvdk3" />
      </concept>
      <concept id="1169194658468" name="jetbrains.mps.lang.core.structure.INamedConcept" flags="ngI" index="TrEIO">
        <property id="1169194664001" name="name" index="TrG5h" />
      </concept>
    </language>
    <language id="c7fb639f-be78-4307-89b0-b5959c3fa8c8" name="jetbrains.mps.lang.text">
      <concept id="155656958578482948" name="jetbrains.mps.lang.text.structure.Word" flags="nn" index="3oM_SD">
        <property id="155656958578482949" name="value" index="3oM_SC" />
      </concept>
      <concept id="2535923850359271782" name="jetbrains.mps.lang.text.structure.Line" flags="nn" index="1PaTwC">
        <child id="2535923850359271783" name="elements" index="1PaTwD" />
      </concept>
    </language>
    <language id="83888646-71ce-4f1c-9c53-c54016f6ad4f" name="jetbrains.mps.baseLanguage.collections">
      <concept id="1204796164442" name="jetbrains.mps.baseLanguage.collections.structure.InternalSequenceOperation" flags="nn" index="23sCx2">
        <child id="1204796294226" name="closure" index="23t8la" />
      </concept>
      <concept id="540871147943773365" name="jetbrains.mps.baseLanguage.collections.structure.SingleArgumentSequenceOperation" flags="nn" index="25WWJ4">
        <child id="540871147943773366" name="argument" index="25WWJ7" />
      </concept>
      <concept id="1226511727824" name="jetbrains.mps.baseLanguage.collections.structure.SetType" flags="in" index="2hMVRd">
        <child id="1226511765987" name="elementType" index="2hN53Y" />
      </concept>
      <concept id="1226516258405" name="jetbrains.mps.baseLanguage.collections.structure.HashSetCreator" flags="nn" index="2i4dXS" />
      <concept id="1151688443754" name="jetbrains.mps.baseLanguage.collections.structure.ListType" flags="in" index="_YKpA">
        <child id="1151688676805" name="elementType" index="_ZDj9" />
      </concept>
      <concept id="1151689724996" name="jetbrains.mps.baseLanguage.collections.structure.SequenceType" flags="in" index="A3Dl8">
        <child id="1151689745422" name="elementType" index="A3Ik2" />
      </concept>
      <concept id="1151702311717" name="jetbrains.mps.baseLanguage.collections.structure.ToListOperation" flags="nn" index="ANE8D" />
      <concept id="1153943597977" name="jetbrains.mps.baseLanguage.collections.structure.ForEachStatement" flags="nn" index="2Gpval">
        <child id="1153944400369" name="variable" index="2Gsz3X" />
        <child id="1153944424730" name="inputSequence" index="2GsD0m" />
      </concept>
      <concept id="1153944193378" name="jetbrains.mps.baseLanguage.collections.structure.ForEachVariable" flags="nr" index="2GrKxI" />
      <concept id="1153944233411" name="jetbrains.mps.baseLanguage.collections.structure.ForEachVariableReference" flags="nn" index="2GrUjf">
        <reference id="1153944258490" name="variable" index="2Gs0qQ" />
      </concept>
      <concept id="1235566554328" name="jetbrains.mps.baseLanguage.collections.structure.AnyOperation" flags="nn" index="2HwmR7" />
      <concept id="1235566831861" name="jetbrains.mps.baseLanguage.collections.structure.AllOperation" flags="nn" index="2HxqBE" />
      <concept id="1237721394592" name="jetbrains.mps.baseLanguage.collections.structure.AbstractContainerCreator" flags="nn" index="HWqM0">
        <child id="1237721435807" name="elementType" index="HW$YZ" />
        <child id="1237731803878" name="copyFrom" index="I$8f6" />
      </concept>
      <concept id="1160600644654" name="jetbrains.mps.baseLanguage.collections.structure.ListCreatorWithInit" flags="nn" index="Tc6Ow" />
      <concept id="1160612413312" name="jetbrains.mps.baseLanguage.collections.structure.AddElementOperation" flags="nn" index="TSZUe" />
      <concept id="1160666733551" name="jetbrains.mps.baseLanguage.collections.structure.AddAllElementsOperation" flags="nn" index="X8dFx" />
      <concept id="1240217271293" name="jetbrains.mps.baseLanguage.collections.structure.LinkedHashSetCreator" flags="nn" index="32HrFt" />
      <concept id="1162935959151" name="jetbrains.mps.baseLanguage.collections.structure.GetSizeOperation" flags="nn" index="34oBXx" />
      <concept id="1240325842691" name="jetbrains.mps.baseLanguage.collections.structure.AsSequenceOperation" flags="nn" index="39bAoz" />
      <concept id="1240687580870" name="jetbrains.mps.baseLanguage.collections.structure.JoinOperation" flags="nn" index="3uJxvA">
        <child id="1240687658305" name="delimiter" index="3uJOhx" />
      </concept>
      <concept id="1165530316231" name="jetbrains.mps.baseLanguage.collections.structure.IsEmptyOperation" flags="nn" index="1v1jN8" />
      <concept id="1225711141656" name="jetbrains.mps.baseLanguage.collections.structure.ListElementAccessExpression" flags="nn" index="1y4W85">
        <child id="1225711182005" name="list" index="1y566C" />
        <child id="1225711191269" name="index" index="1y58nS" />
      </concept>
      <concept id="1202120902084" name="jetbrains.mps.baseLanguage.collections.structure.WhereOperation" flags="nn" index="3zZkjj" />
      <concept id="1202128969694" name="jetbrains.mps.baseLanguage.collections.structure.SelectOperation" flags="nn" index="3$u5V9" />
      <concept id="1184963466173" name="jetbrains.mps.baseLanguage.collections.structure.ToArrayOperation" flags="nn" index="3_kTaI" />
      <concept id="9042586985346099698" name="jetbrains.mps.baseLanguage.collections.structure.MultiForEachStatement" flags="nn" index="1_o_46">
        <child id="9042586985346099734" name="forEach" index="1_o_by" />
      </concept>
      <concept id="9042586985346099733" name="jetbrains.mps.baseLanguage.collections.structure.MultiForEachPair" flags="ng" index="1_o_bx">
        <child id="9042586985346099778" name="variable" index="1_o_aQ" />
        <child id="9042586985346099735" name="input" index="1_o_bz" />
      </concept>
      <concept id="9042586985346099736" name="jetbrains.mps.baseLanguage.collections.structure.MultiForEachVariable" flags="ng" index="1_o_bG" />
      <concept id="1172254888721" name="jetbrains.mps.baseLanguage.collections.structure.ContainsOperation" flags="nn" index="3JPx81" />
      <concept id="8293956702609956630" name="jetbrains.mps.baseLanguage.collections.structure.MultiForEachVariableReference" flags="nn" index="3M$PaV">
        <reference id="8293956702609966325" name="variable" index="3M$S_o" />
      </concept>
    </language>
  </registry>
  <node concept="312cEu" id="3OxOldILH8I">
    <property role="TrG5h" value="MergeDriverInstaller" />
    <node concept="3Tm1VV" id="3OxOldILH8J" role="1B3o_S" />
    <node concept="Wx3nA" id="7uJhfkq_S05" role="jymVt">
      <property role="TrG5h" value="DIALOG_LOCK_KEY" />
      <property role="3TUv4t" value="true" />
      <node concept="17QB3L" id="7uJhfkqAEZf" role="1tU5fm" />
      <node concept="Xl_RD" id="7uJhfkqzpF1" role="33vP2m">
        <property role="Xl_RC" value="mps.vcs.addons.dialog.active" />
      </node>
    </node>
    <node concept="Wx3nA" id="7uJhfkq_S08" role="jymVt">
      <property role="TrG5h" value="CHECKING_TASK_TITLE" />
      <property role="3TUv4t" value="true" />
      <node concept="17QB3L" id="7uJhfkqAIEl" role="1tU5fm" />
      <node concept="Xl_RD" id="7uJhfkqz2yf" role="33vP2m">
        <property role="Xl_RC" value="Checking VCS add-ons" />
      </node>
    </node>
    <node concept="3clFbW" id="3OxOldILH8K" role="jymVt">
      <node concept="3cqZAl" id="3OxOldILH8L" role="3clF45" />
      <node concept="3Tm6S6" id="vM_ZBYY$vh" role="1B3o_S" />
      <node concept="3clFbS" id="3OxOldILH8N" role="3clF47" />
    </node>
    <node concept="2YIFZL" id="3OxOldILH8O" role="jymVt">
      <property role="TrG5h" value="isApplicable" />
      <node concept="37vLTG" id="3OxOldILK1B" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="3OxOldILK1D" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="10P_77" id="3OxOldILLFN" role="3clF45" />
      <node concept="3Tm1VV" id="3OxOldILH8Q" role="1B3o_S" />
      <node concept="3clFbS" id="3OxOldILH8R" role="3clF47">
        <node concept="3clFbF" id="SERxxVoQll" role="3cqZAp">
          <node concept="2YIFZM" id="7seEU4yR6Ui" role="3clFbG">
            <ref role="37wK5l" to="4rb9:60S3DtlPd$R" resolve="isGitPluginEnabled" />
            <ref role="1Pybhc" to="4rb9:60S3DtlPd$o" resolve="PluginUtil" />
          </node>
        </node>
      </node>
    </node>
    <node concept="2YIFZL" id="3LKVexu7XiU" role="jymVt">
      <property role="TrG5h" value="getCompositeState" />
      <node concept="37vLTG" id="3LKVexu7XiV" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="3LKVexu7XiW" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="37vLTG" id="3LKVexu7XiX" role="3clF46">
        <property role="TrG5h" value="allVcses" />
        <node concept="10P_77" id="3LKVexu7XiY" role="1tU5fm" />
      </node>
      <node concept="3uibUv" id="3LKVexu7XkQ" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3Tm1VV" id="3LKVexu7Xj2" role="1B3o_S" />
      <node concept="3clFbS" id="3LKVexu7Xj3" role="3clF47">
        <node concept="3cpWs8" id="3LKVexu7Xj4" role="3cqZAp">
          <node concept="3cpWsn" id="3LKVexu7Xj5" role="3cpWs9">
            <property role="TrG5h" value="installers" />
            <node concept="A3Dl8" id="3LKVexu7Xj6" role="1tU5fm">
              <node concept="3uibUv" id="3LKVexu7Xj7" role="A3Ik2">
                <ref role="3uigEE" node="1crbmp8Of6i" resolve="AbstractInstaller" />
              </node>
            </node>
            <node concept="2YIFZM" id="3LKVexu7Xj8" role="33vP2m">
              <ref role="1Pybhc" to="33ny:~Arrays" resolve="Arrays" />
              <ref role="37wK5l" to="33ny:~Arrays.asList(java.lang.Object...)" resolve="asList" />
              <node concept="2ShNRf" id="71_7HOKWnVt" role="37wK5m">
                <node concept="1pGfFk" id="71_7HOKWnVu" role="2ShVmc">
                  <ref role="37wK5l" node="5HR7KzqmxlW" resolve="GitGlobalConfigFixesInstaller" />
                  <node concept="37vLTw" id="2BHiRxgmy$7" role="37wK5m">
                    <ref role="3cqZAo" node="3LKVexu7XiV" resolve="project" />
                  </node>
                </node>
              </node>
              <node concept="2ShNRf" id="3LKVexu7Xj9" role="37wK5m">
                <node concept="1pGfFk" id="3LKVexu7Xja" role="2ShVmc">
                  <ref role="37wK5l" node="vM_ZBYYzCO" resolve="GitMergeDriverInstaller" />
                  <node concept="37vLTw" id="2BHiRxgmb0a" role="37wK5m">
                    <ref role="3cqZAo" node="3LKVexu7XiV" resolve="project" />
                  </node>
                </node>
              </node>
              <node concept="2ShNRf" id="3LKVexu7Xjc" role="37wK5m">
                <node concept="1pGfFk" id="3LKVexu7Xjd" role="2ShVmc">
                  <ref role="37wK5l" node="6eynC1jZD56" resolve="GitRepositoriesInstaller" />
                  <node concept="37vLTw" id="2BHiRxgha54" role="37wK5m">
                    <ref role="3cqZAo" node="3LKVexu7XiV" resolve="project" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3LKVexu7Xjn" role="3cqZAp">
          <node concept="3clFbS" id="3LKVexu7Xjo" role="3clFbx">
            <node concept="3cpWs8" id="3LKVexu7Xjp" role="3cqZAp">
              <node concept="3cpWsn" id="3LKVexu7Xjq" role="3cpWs9">
                <property role="TrG5h" value="directoryMappings" />
                <node concept="_YKpA" id="3LKVexu7Xjr" role="1tU5fm">
                  <node concept="3uibUv" id="3LKVexu7Xjs" role="_ZDj9">
                    <ref role="3uigEE" to="jlcv:~VcsDirectoryMapping" resolve="VcsDirectoryMapping" />
                  </node>
                </node>
                <node concept="2OqwBi" id="3LKVexu7Xjt" role="33vP2m">
                  <node concept="2YIFZM" id="3LKVexu7Xju" role="2Oq$k0">
                    <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getInstance(com.intellij.openapi.project.Project)" resolve="getInstance" />
                    <ref role="1Pybhc" to="jlcv:~ProjectLevelVcsManager" resolve="ProjectLevelVcsManager" />
                    <node concept="37vLTw" id="2BHiRxgl6u2" role="37wK5m">
                      <ref role="3cqZAo" node="3LKVexu7XiV" resolve="project" />
                    </node>
                  </node>
                  <node concept="liA8E" id="3LKVexu7Xjw" role="2OqNvi">
                    <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getDirectoryMappings()" resolve="getDirectoryMappings" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="3LKVexu7Xjx" role="3cqZAp">
              <node concept="37vLTI" id="3LKVexu7Xjy" role="3clFbG">
                <node concept="2OqwBi" id="3LKVexu7Xjz" role="37vLTx">
                  <node concept="37vLTw" id="3GM_nagTtUV" role="2Oq$k0">
                    <ref role="3cqZAo" node="3LKVexu7Xj5" resolve="installers" />
                  </node>
                  <node concept="3zZkjj" id="3LKVexu7Xj_" role="2OqNvi">
                    <node concept="1bVj0M" id="3LKVexu7XjA" role="23t8la">
                      <node concept="3clFbS" id="3LKVexu7XjB" role="1bW5cS">
                        <node concept="3clFbF" id="3LKVexu7XjC" role="3cqZAp">
                          <node concept="2OqwBi" id="3LKVexu7XjD" role="3clFbG">
                            <node concept="37vLTw" id="3GM_nagTufi" role="2Oq$k0">
                              <ref role="3cqZAo" node="3LKVexu7Xjq" resolve="directoryMappings" />
                            </node>
                            <node concept="2HwmR7" id="3LKVexu7XjF" role="2OqNvi">
                              <node concept="1bVj0M" id="3LKVexu7XjG" role="23t8la">
                                <node concept="3clFbS" id="3LKVexu7XjH" role="1bW5cS">
                                  <node concept="3clFbF" id="3LKVexu7XjI" role="3cqZAp">
                                    <node concept="2OqwBi" id="3LKVexu7XjJ" role="3clFbG">
                                      <node concept="2OqwBi" id="3LKVexu7XjK" role="2Oq$k0">
                                        <node concept="37vLTw" id="2BHiRxgkX_A" role="2Oq$k0">
                                          <ref role="3cqZAo" node="5W7E4fV0XSE" resolve="dm" />
                                        </node>
                                        <node concept="liA8E" id="3LKVexu7XjM" role="2OqNvi">
                                          <ref role="37wK5l" to="jlcv:~VcsDirectoryMapping.getVcs()" resolve="getVcs" />
                                        </node>
                                      </node>
                                      <node concept="liA8E" id="3LKVexu7XjN" role="2OqNvi">
                                        <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                                        <node concept="2OqwBi" id="3LKVexu7XjO" role="37wK5m">
                                          <node concept="37vLTw" id="2BHiRxglyL7" role="2Oq$k0">
                                            <ref role="3cqZAo" node="5W7E4fV0XSG" resolve="i" />
                                          </node>
                                          <node concept="liA8E" id="3LKVexu7XjQ" role="2OqNvi">
                                            <ref role="37wK5l" node="63ZcAL22cl_" resolve="getAffectedVcsName" />
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                </node>
                                <node concept="gl6BB" id="5W7E4fV0XSE" role="1bW2Oz">
                                  <property role="TrG5h" value="dm" />
                                  <node concept="2jxLKc" id="5W7E4fV0XSF" role="1tU5fm" />
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="gl6BB" id="5W7E4fV0XSG" role="1bW2Oz">
                        <property role="TrG5h" value="i" />
                        <node concept="2jxLKc" id="5W7E4fV0XSH" role="1tU5fm" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="37vLTw" id="3GM_nagTu5s" role="37vLTJ">
                  <ref role="3cqZAo" node="3LKVexu7Xj5" resolve="installers" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3fqX7Q" id="3LKVexu7XjW" role="3clFbw">
            <node concept="37vLTw" id="2BHiRxgmqgg" role="3fr31v">
              <ref role="3cqZAo" node="3LKVexu7XiX" resolve="allVcses" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="5qoUO7bbpMs" role="3cqZAp">
          <node concept="3cpWsn" id="5qoUO7bbpMv" role="3cpWs9">
            <property role="TrG5h" value="states" />
            <property role="2Lvdk3" value="states" />
            <node concept="_YKpA" id="5qoUO7bbpMx" role="1tU5fm">
              <node concept="3uibUv" id="5qoUO7bbpMz" role="_ZDj9">
                <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
            <node concept="2OqwBi" id="5qoUO7bbpM$" role="33vP2m">
              <node concept="2OqwBi" id="5qoUO7bbpMB" role="2Oq$k0">
                <node concept="37vLTw" id="5qoUO7bbpME" role="2Oq$k0">
                  <ref role="3cqZAo" node="3LKVexu7Xj5" resolve="installers" />
                </node>
                <node concept="3$u5V9" id="5qoUO7bbpMF" role="2OqNvi">
                  <node concept="1bVj0M" id="5qoUO7bbpMK" role="23t8la">
                    <node concept="gl6BB" id="5qoUO7bbpMM" role="1bW2Oz">
                      <property role="TrG5h" value="i" />
                      <property role="2Lvdk3" value="i" />
                      <node concept="2jxLKc" id="5qoUO7bbpMO" role="1tU5fm" />
                    </node>
                    <node concept="3clFbS" id="5qoUO7bbpMP" role="1bW5cS">
                      <node concept="3clFbF" id="5qoUO7bbpMQ" role="3cqZAp">
                        <node concept="2OqwBi" id="5qoUO7bbpMS" role="3clFbG">
                          <node concept="37vLTw" id="5qoUO7bbpMV" role="2Oq$k0">
                            <ref role="3cqZAo" node="5qoUO7bbpMM" resolve="i" />
                          </node>
                          <node concept="liA8E" id="5qoUO7bbpMW" role="2OqNvi">
                            <ref role="37wK5l" node="1crbmp8Of6X" resolve="getCurrentState" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="ANE8D" id="5qoUO7bbpMX" role="2OqNvi" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3LKVexu7Xkd" role="3cqZAp">
          <node concept="3clFbS" id="3LKVexu7Xke" role="3clFbx">
            <node concept="3cpWs6" id="3LKVexu7Xkn" role="3cqZAp">
              <node concept="Rm8GO" id="3LKVexu7Xkq" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="2OqwBi" id="5qoUO7bbqtt" role="3clFbw">
            <node concept="37vLTw" id="5qoUO7bbqtw" role="2Oq$k0">
              <ref role="3cqZAo" node="5qoUO7bbpMv" resolve="states" />
            </node>
            <node concept="3JPx81" id="5qoUO7bbqtx" role="2OqNvi">
              <node concept="Rm8GO" id="5qoUO7bbqtz" role="25WWJ7">
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
              </node>
            </node>
          </node>
          <node concept="3eNFk2" id="3LKVexu7Xkr" role="3eNLev">
            <node concept="3clFbS" id="3LKVexu7Xkt" role="3eOfB_">
              <node concept="3cpWs6" id="3LKVexu7XkG" role="3cqZAp">
                <node concept="Rm8GO" id="3LKVexu7XkJ" role="3cqZAk">
                  <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
              </node>
            </node>
            <node concept="2OqwBi" id="5qoUO7bbrfG" role="3eO9$A">
              <node concept="37vLTw" id="5qoUO7bbrfJ" role="2Oq$k0">
                <ref role="3cqZAo" node="5qoUO7bbpMv" resolve="states" />
              </node>
              <node concept="3JPx81" id="5qoUO7bbrfK" role="2OqNvi">
                <node concept="Rm8GO" id="5qoUO7bbrfM" role="25WWJ7">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbJ" id="SERxxVkqBI" role="9aQIa">
            <node concept="2OqwBi" id="5qoUO7bbrRR" role="3clFbw">
              <node concept="37vLTw" id="5qoUO7bbrRU" role="2Oq$k0">
                <ref role="3cqZAo" node="5qoUO7bbpMv" resolve="states" />
              </node>
              <node concept="3JPx81" id="5qoUO7bbrRV" role="2OqNvi">
                <node concept="Rm8GO" id="5qoUO7bbrRX" role="25WWJ7">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="SERxxVkqBK" role="3clFbx">
              <node concept="3cpWs6" id="3LKVexu7XkM" role="3cqZAp">
                <node concept="Rm8GO" id="3LKVexu7XkP" role="3cqZAk">
                  <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
              </node>
            </node>
            <node concept="9aQIb" id="SERxxVmM87" role="9aQIa">
              <node concept="3clFbS" id="SERxxVmM88" role="9aQI4">
                <node concept="3cpWs6" id="SERxxVmMts" role="3cqZAp">
                  <node concept="Rm8GO" id="SERxxVmTia" role="3cqZAk">
                    <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2YIFZL" id="3OxOldILLP6" role="jymVt">
      <property role="TrG5h" value="installWhereNeeded" />
      <node concept="3cqZAl" id="3OxOldILLP7" role="3clF45" />
      <node concept="3Tm1VV" id="3OxOldILLP8" role="1B3o_S" />
      <node concept="37vLTG" id="3OxOldILLTR" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="3OxOldILLTS" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="3clFbS" id="7uJhfkqvqR$" role="3clF47">
        <node concept="3clFbF" id="7uJhfkqzJsf" role="3cqZAp">
          <node concept="2OqwBi" id="7uJhfkqzJsN" role="3clFbG">
            <node concept="2YIFZM" id="7uJhfkqzJs$" role="2Oq$k0">
              <ref role="1Pybhc" to="bd8o:~ApplicationManager" resolve="ApplicationManager" />
              <ref role="37wK5l" to="bd8o:~ApplicationManager.getApplication()" resolve="getApplication" />
            </node>
            <node concept="liA8E" id="7uJhfkqzJsO" role="2OqNvi">
              <ref role="37wK5l" to="bd8o:~Application.assertIsDispatchThread()" resolve="assertIsDispatchThread" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="7uJhfkqtkY5" role="3cqZAp">
          <node concept="3cpWsn" id="7uJhfkqtkY4" role="3cpWs9">
            <property role="3TUv4t" value="true" />
            <property role="TrG5h" value="dialogLock" />
            <node concept="3uibUv" id="7uJhfkqzvUE" role="1tU5fm">
              <ref role="3uigEE" to="j86o:~BackgroundableActionLock" resolve="BackgroundableActionLock" />
            </node>
            <node concept="2YIFZM" id="7uJhfkqzpEZ" role="33vP2m">
              <ref role="1Pybhc" to="j86o:~BackgroundableActionLock" resolve="BackgroundableActionLock" />
              <ref role="37wK5l" to="j86o:~BackgroundableActionLock.getLock(com.intellij.openapi.project.Project,java.lang.Object...)" resolve="getLock" />
              <node concept="37vLTw" id="7uJhfkqzpF0" role="37wK5m">
                <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
              </node>
              <node concept="37vLTw" id="7uJhfkqA4T5" role="37wK5m">
                <ref role="3cqZAo" node="7uJhfkq_S05" resolve="DIALOG_LOCK_KEY" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="7uJhfkqtkY9" role="3cqZAp">
          <node concept="22lmx$" id="7uJhfkqtkYa" role="3clFbw">
            <node concept="2OqwBi" id="7uJhfkqtl09" role="3uHU7B">
              <node concept="37vLTw" id="7uJhfkqtkYD" role="2Oq$k0">
                <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
              </node>
              <node concept="liA8E" id="7uJhfkqtl0a" role="2OqNvi">
                <ref role="37wK5l" to="1m72:~ComponentManager.isDisposed()" resolve="isDisposed" />
              </node>
            </node>
            <node concept="2OqwBi" id="7uJhfkqzyNm" role="3uHU7w">
              <node concept="37vLTw" id="7uJhfkqzyNb" role="2Oq$k0">
                <ref role="3cqZAo" node="7uJhfkqtkY4" resolve="dialogLock" />
              </node>
              <node concept="liA8E" id="7uJhfkqzyNn" role="2OqNvi">
                <ref role="37wK5l" to="j86o:~BackgroundableActionLock.isLocked()" resolve="isLocked" />
              </node>
            </node>
          </node>
          <node concept="3clFbS" id="7uJhfkqtkYh" role="3clFbx">
            <node concept="3cpWs6" id="7uJhfkqtkYi" role="3cqZAp" />
          </node>
        </node>
        <node concept="3clFbF" id="7uJhfkqzDeC" role="3cqZAp">
          <node concept="2OqwBi" id="7uJhfkqzDeR" role="3clFbG">
            <node concept="37vLTw" id="7uJhfkqzDeG" role="2Oq$k0">
              <ref role="3cqZAo" node="7uJhfkqtkY4" resolve="dialogLock" />
            </node>
            <node concept="liA8E" id="7uJhfkqzDeS" role="2OqNvi">
              <ref role="37wK5l" to="j86o:~BackgroundableActionLock.lock()" resolve="lock" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="7uJhfkqz2xn" role="3cqZAp">
          <node concept="2OqwBi" id="7uJhfkqz2yG" role="3clFbG">
            <node concept="2ShNRf" id="7uJhfkqz2xp" role="2Oq$k0">
              <node concept="YeOm9" id="7uJhfkqz2xq" role="2ShVmc">
                <node concept="1Y3b0j" id="7uJhfkqz2xr" role="YeSDq">
                  <ref role="1Y3XeK" to="xygl:~Task$Backgroundable" resolve="Task.Backgroundable" />
                  <ref role="37wK5l" to="xygl:~Task$Backgroundable.&lt;init&gt;(com.intellij.openapi.project.Project,java.lang.String,boolean)" resolve="Task.Backgroundable" />
                  <node concept="312cEg" id="7uJhfkqz2xs" role="jymVt">
                    <property role="TrG5h" value="myGitFixes" />
                    <node concept="3uibUv" id="7uJhfkqz2xu" role="1tU5fm">
                      <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
                      <node concept="3uibUv" id="7uJhfkqz2xv" role="11_B2D">
                        <ref role="3uigEE" node="5HR7KzqmxlV" resolve="GitGlobalConfigFixesInstaller" />
                      </node>
                    </node>
                    <node concept="3Tm6S6" id="7uJhfkqz2xw" role="1B3o_S" />
                  </node>
                  <node concept="312cEg" id="7uJhfkqz2xx" role="jymVt">
                    <property role="TrG5h" value="myGitDriver" />
                    <node concept="3uibUv" id="7uJhfkqz2xz" role="1tU5fm">
                      <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
                      <node concept="3uibUv" id="7uJhfkqz2x$" role="11_B2D">
                        <ref role="3uigEE" node="vM_ZBYYzCM" resolve="GitMergeDriverInstaller" />
                      </node>
                    </node>
                    <node concept="3Tm6S6" id="7uJhfkqz2x_" role="1B3o_S" />
                  </node>
                  <node concept="312cEg" id="7uJhfkqz2xA" role="jymVt">
                    <property role="TrG5h" value="myGitRepos" />
                    <node concept="3uibUv" id="7uJhfkqz2xC" role="1tU5fm">
                      <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
                      <node concept="3uibUv" id="7uJhfkqz2xD" role="11_B2D">
                        <ref role="3uigEE" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
                      </node>
                    </node>
                    <node concept="3Tm6S6" id="7uJhfkqz2xE" role="1B3o_S" />
                  </node>
                  <node concept="3clFb_" id="7uJhfkqz2xF" role="jymVt">
                    <property role="TrG5h" value="run" />
                    <node concept="2AHcQZ" id="7uJhfkqz2xG" role="2AJF6D">
                      <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                    </node>
                    <node concept="37vLTG" id="7uJhfkqz2xH" role="3clF46">
                      <property role="TrG5h" value="indicator" />
                      <node concept="3uibUv" id="7uJhfkqz2xI" role="1tU5fm">
                        <ref role="3uigEE" to="xygl:~ProgressIndicator" resolve="ProgressIndicator" />
                      </node>
                      <node concept="2AHcQZ" id="7uJhfkq_1Tf" role="2AJF6D">
                        <ref role="2AI5Lk" to="mhfn:~NotNull" resolve="NotNull" />
                      </node>
                    </node>
                    <node concept="3clFbS" id="7uJhfkqz2xJ" role="3clF47">
                      <node concept="3clFbJ" id="7uJhfkqnrOY" role="3cqZAp">
                        <node concept="2OqwBi" id="7uJhfkqnrPX" role="3clFbw">
                          <node concept="37vLTw" id="7uJhfkqnrP0" role="2Oq$k0">
                            <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                          </node>
                          <node concept="liA8E" id="7uJhfkqnrPY" role="2OqNvi">
                            <ref role="37wK5l" to="1m72:~ComponentManager.isDisposed()" resolve="isDisposed" />
                          </node>
                        </node>
                        <node concept="3clFbS" id="7uJhfkqnrP1" role="3clFbx">
                          <node concept="3cpWs6" id="7uJhfkqnrP2" role="3cqZAp" />
                        </node>
                      </node>
                      <node concept="3clFbF" id="7uJhfkqz2xK" role="3cqZAp">
                        <node concept="2OqwBi" id="7uJhfkqz2z9" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkqz2yM" role="2Oq$k0">
                            <ref role="3cqZAo" node="7uJhfkqz2xH" resolve="indicator" />
                          </node>
                          <node concept="liA8E" id="7uJhfkqz2za" role="2OqNvi">
                            <ref role="37wK5l" to="xygl:~ProgressIndicator.checkCanceled()" resolve="checkCanceled" />
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbF" id="7uJhfkqz2xM" role="3cqZAp">
                        <node concept="37vLTI" id="7uJhfkqz2xN" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkqz2xO" role="37vLTJ">
                            <ref role="3cqZAo" node="7uJhfkqz2xs" resolve="myGitFixes" />
                          </node>
                          <node concept="2ShNRf" id="7uJhfkqnrP7" role="37vLTx">
                            <node concept="1pGfFk" id="7uJhfkqnrP8" role="2ShVmc">
                              <property role="373rjd" value="true" />
                              <ref role="37wK5l" node="7uJhfkqlZ6Q" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
                              <node concept="2ShNRf" id="7uJhfkqnrPZ" role="37wK5m">
                                <node concept="1pGfFk" id="7uJhfkqnrQa" role="2ShVmc">
                                  <ref role="37wK5l" node="5HR7KzqmxlW" resolve="GitGlobalConfigFixesInstaller" />
                                  <node concept="37vLTw" id="7uJhfkqnrQb" role="37wK5m">
                                    <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="7uJhfkqnrPb" role="1pMfVU">
                                <ref role="3uigEE" node="5HR7KzqmxlV" resolve="GitGlobalConfigFixesInstaller" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbF" id="7uJhfkqz2xQ" role="3cqZAp">
                        <node concept="2OqwBi" id="7uJhfkqz2zk" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkqz2yS" role="2Oq$k0">
                            <ref role="3cqZAo" node="7uJhfkqz2xH" resolve="indicator" />
                          </node>
                          <node concept="liA8E" id="7uJhfkqz2zl" role="2OqNvi">
                            <ref role="37wK5l" to="xygl:~ProgressIndicator.checkCanceled()" resolve="checkCanceled" />
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbF" id="7uJhfkqz2xS" role="3cqZAp">
                        <node concept="37vLTI" id="7uJhfkqz2xT" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkqz2xU" role="37vLTJ">
                            <ref role="3cqZAo" node="7uJhfkqz2xx" resolve="myGitDriver" />
                          </node>
                          <node concept="2ShNRf" id="7uJhfkqnrPg" role="37vLTx">
                            <node concept="1pGfFk" id="7uJhfkqnrPh" role="2ShVmc">
                              <property role="373rjd" value="true" />
                              <ref role="37wK5l" node="7uJhfkqlZ6Q" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
                              <node concept="2ShNRf" id="7uJhfkqnrQc" role="37wK5m">
                                <node concept="1pGfFk" id="7uJhfkqnrQn" role="2ShVmc">
                                  <ref role="37wK5l" node="vM_ZBYYzCO" resolve="GitMergeDriverInstaller" />
                                  <node concept="37vLTw" id="7uJhfkqnrQo" role="37wK5m">
                                    <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="7uJhfkqnrPk" role="1pMfVU">
                                <ref role="3uigEE" node="vM_ZBYYzCM" resolve="GitMergeDriverInstaller" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbF" id="7uJhfkqz2xW" role="3cqZAp">
                        <node concept="2OqwBi" id="7uJhfkqz2zv" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkqz2yY" role="2Oq$k0">
                            <ref role="3cqZAo" node="7uJhfkqz2xH" resolve="indicator" />
                          </node>
                          <node concept="liA8E" id="7uJhfkqz2zw" role="2OqNvi">
                            <ref role="37wK5l" to="xygl:~ProgressIndicator.checkCanceled()" resolve="checkCanceled" />
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbF" id="7uJhfkqz2xY" role="3cqZAp">
                        <node concept="37vLTI" id="7uJhfkqz2xZ" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkqz2y0" role="37vLTJ">
                            <ref role="3cqZAo" node="7uJhfkqz2xA" resolve="myGitRepos" />
                          </node>
                          <node concept="2ShNRf" id="7uJhfkqnrPp" role="37vLTx">
                            <node concept="1pGfFk" id="7uJhfkqnrPq" role="2ShVmc">
                              <property role="373rjd" value="true" />
                              <ref role="37wK5l" node="7uJhfkqlZ6Q" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
                              <node concept="2ShNRf" id="7uJhfkqnrQp" role="37wK5m">
                                <node concept="1pGfFk" id="7uJhfkqnrQ$" role="2ShVmc">
                                  <ref role="37wK5l" node="6eynC1jZD56" resolve="GitRepositoriesInstaller" />
                                  <node concept="37vLTw" id="7uJhfkqnrQ_" role="37wK5m">
                                    <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3uibUv" id="7uJhfkqnrPt" role="1pMfVU">
                                <ref role="3uigEE" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="3Tm1VV" id="7uJhfkqz2y2" role="1B3o_S" />
                    <node concept="3cqZAl" id="7uJhfkqz2y3" role="3clF45" />
                  </node>
                  <node concept="3clFb_" id="7uJhfkqz2y4" role="jymVt">
                    <property role="TrG5h" value="onSuccess" />
                    <node concept="2AHcQZ" id="7uJhfkqz2y5" role="2AJF6D">
                      <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                    </node>
                    <node concept="3clFbS" id="7uJhfkqz2y6" role="3clF47">
                      <node concept="3clFbJ" id="7uJhfkqnrQS" role="3cqZAp">
                        <node concept="3fqX7Q" id="7uJhfkqnrQT" role="3clFbw">
                          <node concept="2OqwBi" id="7uJhfkqnrRf" role="3fr31v">
                            <node concept="37vLTw" id="7uJhfkqnrQV" role="2Oq$k0">
                              <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                            </node>
                            <node concept="liA8E" id="7uJhfkqnrRg" role="2OqNvi">
                              <ref role="37wK5l" to="1m72:~ComponentManager.isDisposed()" resolve="isDisposed" />
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbS" id="7uJhfkqnrQW" role="3clFbx">
                          <node concept="3clFbF" id="1dKJ6hCbKTL" role="3cqZAp">
                            <node concept="2OqwBi" id="1dKJ6hCbKTM" role="3clFbG">
                              <node concept="2ShNRf" id="1dKJ6hCbKTN" role="2Oq$k0">
                                <node concept="1pGfFk" id="1dKJ6hCbKTO" role="2ShVmc">
                                  <ref role="37wK5l" node="5k0aSfJ$Oi8" resolve="MergeDriverOptionsDialog" />
                                  <node concept="37vLTw" id="2BHiRxglwbo" role="37wK5m">
                                    <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                                  </node>
                                  <node concept="37vLTw" id="7uJhfkqnrR2" role="37wK5m">
                                    <ref role="3cqZAo" node="7uJhfkqz2xs" resolve="myGitFixes" />
                                  </node>
                                  <node concept="37vLTw" id="7uJhfkqnrR3" role="37wK5m">
                                    <ref role="3cqZAo" node="7uJhfkqz2xx" resolve="myGitDriver" />
                                  </node>
                                  <node concept="37vLTw" id="7uJhfkqnrR4" role="37wK5m">
                                    <ref role="3cqZAo" node="7uJhfkqz2xA" resolve="myGitRepos" />
                                  </node>
                                </node>
                              </node>
                              <node concept="liA8E" id="5cI_JFr9gRw" role="2OqNvi">
                                <ref role="37wK5l" to="jkm4:~DialogWrapper.show()" resolve="show" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="3Tm1VV" id="7uJhfkqz2y7" role="1B3o_S" />
                    <node concept="3cqZAl" id="7uJhfkqz2y8" role="3clF45" />
                  </node>
                  <node concept="3clFb_" id="7uJhfkqz2y9" role="jymVt">
                    <property role="TrG5h" value="onFinished" />
                    <node concept="2AHcQZ" id="7uJhfkqz2ya" role="2AJF6D">
                      <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                    </node>
                    <node concept="3clFbS" id="7uJhfkqz2yb" role="3clF47">
                      <node concept="3clFbF" id="7uJhfkq$i2s" role="3cqZAp">
                        <node concept="2OqwBi" id="7uJhfkq$i2L" role="3clFbG">
                          <node concept="37vLTw" id="7uJhfkq$i2y" role="2Oq$k0">
                            <ref role="3cqZAo" node="7uJhfkqtkY4" resolve="dialogLock" />
                          </node>
                          <node concept="liA8E" id="7uJhfkq$i2M" role="2OqNvi">
                            <ref role="37wK5l" to="j86o:~BackgroundableActionLock.unlock()" resolve="unlock" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="3Tm1VV" id="7uJhfkqz2yc" role="1B3o_S" />
                    <node concept="3cqZAl" id="7uJhfkqz2yd" role="3clF45" />
                  </node>
                  <node concept="37vLTw" id="7uJhfkqz2ye" role="37wK5m">
                    <ref role="3cqZAo" node="3OxOldILLTR" resolve="project" />
                  </node>
                  <node concept="37vLTw" id="7uJhfkqAeSY" role="37wK5m">
                    <ref role="3cqZAo" node="7uJhfkq_S08" resolve="CHECKING_TASK_TITLE" />
                  </node>
                  <node concept="3clFbT" id="7uJhfkqz2yg" role="37wK5m">
                    <property role="3clFbU" value="true" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="liA8E" id="7uJhfkqz2yH" role="2OqNvi">
              <ref role="37wK5l" to="xygl:~Task.queue()" resolve="queue" />
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="vM_ZBYYyRC">
    <property role="TrG5h" value="GitRepositoriesInstaller" />
    <property role="3GE5qa" value="installers" />
    <node concept="3uibUv" id="1crbmp8Oh_$" role="1zkMxy">
      <ref role="3uigEE" node="1crbmp8Of6i" resolve="AbstractInstaller" />
    </node>
    <node concept="Wx3nA" id="nN$kLwgV7i" role="jymVt">
      <property role="TrG5h" value="ATTRIBUTES_FILE" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="nN$kLwgV7j" role="1B3o_S" />
      <node concept="17QB3L" id="nN$kLwgV7k" role="1tU5fm" />
      <node concept="Xl_RD" id="nN$kLwgV7l" role="33vP2m">
        <property role="Xl_RC" value=".gitattributes" />
      </node>
    </node>
    <node concept="3clFbW" id="6eynC1jZD56" role="jymVt">
      <node concept="3cqZAl" id="6eynC1jZD57" role="3clF45" />
      <node concept="3clFbS" id="6eynC1jZD59" role="3clF47">
        <node concept="XkiVB" id="6eynC1jZD5a" role="3cqZAp">
          <ref role="37wK5l" node="1crbmp8Of6J" resolve="AbstractInstaller" />
          <node concept="37vLTw" id="2BHiRxghfX$" role="37wK5m">
            <ref role="3cqZAo" node="6eynC1jZD5b" resolve="project" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="6eynC1jZD5b" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="6eynC1jZD5d" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="3Tm1VV" id="4beN9J2CHEJ" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="1crbmp8OhA6" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="install" />
      <node concept="3uibUv" id="1crbmp8OhA7" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3Tmbuc" id="1crbmp8OhA8" role="1B3o_S" />
      <node concept="37vLTG" id="1crbmp8OhA9" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="1crbmp8OhAa" role="1tU5fm" />
      </node>
      <node concept="2AHcQZ" id="1crbmp8OhAb" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
      <node concept="3clFbS" id="1crbmp8OhAc" role="3clF47">
        <node concept="3clFbJ" id="6v$pYWLqGI0" role="3cqZAp">
          <node concept="3clFbS" id="6v$pYWLqGI1" role="3clFbx">
            <node concept="3cpWs6" id="6v$pYWLqGI2" role="3cqZAp">
              <node concept="Rm8GO" id="SERxxVN4lA" role="3cqZAk">
                <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3fqX7Q" id="6v$pYWLqGI4" role="3clFbw">
            <node concept="2YIFZM" id="6v$pYWLqGI5" role="3fr31v">
              <ref role="37wK5l" to="4rb9:60S3DtlPd$R" resolve="isGitPluginEnabled" />
              <ref role="1Pybhc" to="4rb9:60S3DtlPd$o" resolve="PluginUtil" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="6eynC1jZD$A" role="3cqZAp">
          <node concept="3cpWsn" id="6eynC1jZD$B" role="3cpWs9">
            <property role="TrG5h" value="gitRoots" />
            <node concept="A3Dl8" id="6eynC1jZD$C" role="1tU5fm">
              <node concept="3uibUv" id="6eynC1jZD$D" role="A3Ik2">
                <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
              </node>
            </node>
            <node concept="1rXfSq" id="4hiugqyzc02" role="33vP2m">
              <ref role="37wK5l" node="1dKJ6hCbyJf" resolve="getGitRoots" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="1crbmp8OhAB" role="3cqZAp">
          <node concept="3clFbS" id="1crbmp8OhAC" role="3clFbx">
            <node concept="3cpWs6" id="1crbmp8OhAU" role="3cqZAp">
              <node concept="Rm8GO" id="1crbmp8OhB4" role="3cqZAk">
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
              </node>
            </node>
          </node>
          <node concept="2OqwBi" id="1crbmp8OhAO" role="3clFbw">
            <node concept="37vLTw" id="3GM_nagTwQc" role="2Oq$k0">
              <ref role="3cqZAo" node="6eynC1jZD$B" resolve="gitRoots" />
            </node>
            <node concept="1v1jN8" id="1crbmp8OhAS" role="2OqNvi" />
          </node>
          <node concept="9aQIb" id="1crbmp8OhB0" role="9aQIa">
            <node concept="3clFbS" id="1crbmp8OhB1" role="9aQI4">
              <node concept="3cpWs8" id="1crbmp8O$n2" role="3cqZAp">
                <node concept="3cpWsn" id="1crbmp8O$n3" role="3cpWs9">
                  <property role="TrG5h" value="states" />
                  <node concept="_YKpA" id="1crbmp8O$n4" role="1tU5fm">
                    <node concept="3uibUv" id="1crbmp8O$n5" role="_ZDj9">
                      <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    </node>
                  </node>
                  <node concept="2OqwBi" id="1crbmp8O$n6" role="33vP2m">
                    <node concept="2OqwBi" id="1crbmp8O$n7" role="2Oq$k0">
                      <node concept="37vLTw" id="3GM_nagTy3c" role="2Oq$k0">
                        <ref role="3cqZAo" node="6eynC1jZD$B" resolve="gitRoots" />
                      </node>
                      <node concept="3$u5V9" id="1crbmp8O$n9" role="2OqNvi">
                        <node concept="1bVj0M" id="1crbmp8O$na" role="23t8la">
                          <node concept="3clFbS" id="1crbmp8O$nb" role="1bW5cS">
                            <node concept="3clFbF" id="1crbmp8O$nc" role="3cqZAp">
                              <node concept="1rXfSq" id="4hiugqystRC" role="3clFbG">
                                <ref role="37wK5l" node="5vvH8dSUfbQ" resolve="installForRootInWrite" />
                                <node concept="2OqwBi" id="1crbmp8O$ne" role="37wK5m">
                                  <node concept="liA8E" id="46_v$3HT$_u" role="2OqNvi">
                                    <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                                  </node>
                                  <node concept="37vLTw" id="2BHiRxglCww" role="2Oq$k0">
                                    <ref role="3cqZAo" node="5W7E4fV0XSO" resolve="r" />
                                  </node>
                                </node>
                                <node concept="37vLTw" id="2BHiRxgl3EI" role="37wK5m">
                                  <ref role="3cqZAo" node="1crbmp8OhA9" resolve="dryRun" />
                                </node>
                              </node>
                            </node>
                          </node>
                          <node concept="gl6BB" id="5W7E4fV0XSO" role="1bW2Oz">
                            <property role="TrG5h" value="r" />
                            <node concept="2jxLKc" id="5W7E4fV0XSP" role="1tU5fm" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="ANE8D" id="1crbmp8O$nk" role="2OqNvi" />
                  </node>
                </node>
              </node>
              <node concept="3clFbJ" id="1crbmp8O$nm" role="3cqZAp">
                <node concept="3clFbS" id="1crbmp8O$nn" role="3clFbx">
                  <node concept="3cpWs6" id="1crbmp8O$nR" role="3cqZAp">
                    <node concept="Rm8GO" id="1crbmp8O$nU" role="3cqZAk">
                      <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                      <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    </node>
                  </node>
                </node>
                <node concept="2OqwBi" id="1crbmp8O$nr" role="3clFbw">
                  <node concept="37vLTw" id="3GM_nagTwSH" role="2Oq$k0">
                    <ref role="3cqZAo" node="1crbmp8O$n3" resolve="states" />
                  </node>
                  <node concept="2HxqBE" id="1crbmp8O$nv" role="2OqNvi">
                    <node concept="1bVj0M" id="1crbmp8O$nw" role="23t8la">
                      <node concept="3clFbS" id="1crbmp8O$nx" role="1bW5cS">
                        <node concept="3clFbF" id="1crbmp8O$n$" role="3cqZAp">
                          <node concept="3clFbC" id="1crbmp8O$nF" role="3clFbG">
                            <node concept="Rm8GO" id="1crbmp8O$nQ" role="3uHU7w">
                              <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                              <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                            </node>
                            <node concept="37vLTw" id="2BHiRxghfKg" role="3uHU7B">
                              <ref role="3cqZAo" node="5W7E4fV0XSQ" resolve="s" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="gl6BB" id="5W7E4fV0XSQ" role="1bW2Oz">
                        <property role="TrG5h" value="s" />
                        <node concept="2jxLKc" id="5W7E4fV0XSR" role="1tU5fm" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="3eNFk2" id="1crbmp8O$nV" role="3eNLev">
                  <node concept="2OqwBi" id="1crbmp8O$nZ" role="3eO9$A">
                    <node concept="37vLTw" id="3GM_nagTxh5" role="2Oq$k0">
                      <ref role="3cqZAo" node="1crbmp8O$n3" resolve="states" />
                    </node>
                    <node concept="2HwmR7" id="1crbmp8O$oq" role="2OqNvi">
                      <node concept="1bVj0M" id="1crbmp8O$or" role="23t8la">
                        <node concept="3clFbS" id="1crbmp8O$os" role="1bW5cS">
                          <node concept="3clFbF" id="1crbmp8O$ot" role="3cqZAp">
                            <node concept="3clFbC" id="1crbmp8O$ou" role="3clFbG">
                              <node concept="Rm8GO" id="1crbmp8O$oz" role="3uHU7w">
                                <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                              </node>
                              <node concept="37vLTw" id="2BHiRxgkWg4" role="3uHU7B">
                                <ref role="3cqZAo" node="5W7E4fV0XSS" resolve="s" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="gl6BB" id="5W7E4fV0XSS" role="1bW2Oz">
                          <property role="TrG5h" value="s" />
                          <node concept="2jxLKc" id="5W7E4fV0XST" role="1tU5fm" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbS" id="1crbmp8O$nX" role="3eOfB_">
                    <node concept="3clFbJ" id="1crbmp8O$oE" role="3cqZAp">
                      <node concept="3clFbS" id="1crbmp8O$oF" role="3clFbx">
                        <node concept="3cpWs6" id="1crbmp8O$ok" role="3cqZAp">
                          <node concept="Rm8GO" id="1crbmp8O$o$" role="3cqZAk">
                            <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                            <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                          </node>
                        </node>
                      </node>
                      <node concept="37vLTw" id="2BHiRxgm9tm" role="3clFbw">
                        <ref role="3cqZAo" node="1crbmp8OhA9" resolve="dryRun" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="9aQIb" id="1crbmp8O$oo" role="9aQIa">
                  <node concept="3clFbS" id="1crbmp8O$op" role="9aQI4">
                    <node concept="3clFbJ" id="1crbmp8O$oJ" role="3cqZAp">
                      <node concept="37vLTw" id="2BHiRxgm5NY" role="3clFbw">
                        <ref role="3cqZAo" node="1crbmp8OhA9" resolve="dryRun" />
                      </node>
                      <node concept="3clFbS" id="1crbmp8O$oL" role="3clFbx">
                        <node concept="3cpWs6" id="1crbmp8O$oN" role="3cqZAp">
                          <node concept="Rm8GO" id="1crbmp8O$oO" role="3cqZAk">
                            <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                            <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="1crbmp8O$qd" role="3cqZAp">
                <node concept="1rXfSq" id="4hiugqyzkbJ" role="3cqZAk">
                  <ref role="37wK5l" node="1crbmp8Oh_L" resolve="installForRoots" />
                  <node concept="37vLTw" id="3GM_nagTush" role="37wK5m">
                    <ref role="3cqZAo" node="6eynC1jZD$B" resolve="gitRoots" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_S7kk" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="1dKJ6hCbyJb" role="jymVt">
      <property role="TrG5h" value="getRootsToInstall" />
      <node concept="10Oyi0" id="1dKJ6hCbyJe" role="3clF45" />
      <node concept="3clFbS" id="1dKJ6hCbyJd" role="3clF47">
        <node concept="3clFbF" id="1dKJ6hCbyKs" role="3cqZAp">
          <node concept="2OqwBi" id="1dKJ6hCbyL7" role="3clFbG">
            <node concept="2OqwBi" id="1dKJ6hCbyKL" role="2Oq$k0">
              <node concept="2OqwBi" id="1dKJ6hCbyKt" role="2Oq$k0">
                <node concept="1rXfSq" id="4hiugqyz9S5" role="2Oq$k0">
                  <ref role="37wK5l" node="1dKJ6hCbyJf" resolve="getGitRoots" />
                </node>
                <node concept="3$u5V9" id="1dKJ6hCbyKv" role="2OqNvi">
                  <node concept="1bVj0M" id="1dKJ6hCbyKw" role="23t8la">
                    <node concept="3clFbS" id="1dKJ6hCbyKx" role="1bW5cS">
                      <node concept="3clFbF" id="1dKJ6hCbyKy" role="3cqZAp">
                        <node concept="1rXfSq" id="4hiugqyswEZ" role="3clFbG">
                          <ref role="37wK5l" node="5vvH8dSUfbQ" resolve="installForRootInWrite" />
                          <node concept="2OqwBi" id="1dKJ6hCbyK$" role="37wK5m">
                            <node concept="liA8E" id="46_v$3HTC$M" role="2OqNvi">
                              <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                            </node>
                            <node concept="37vLTw" id="2BHiRxglnp8" role="2Oq$k0">
                              <ref role="3cqZAo" node="5W7E4fV0XSU" resolve="r" />
                            </node>
                          </node>
                          <node concept="3clFbT" id="1dKJ6hCbyKB" role="37wK5m">
                            <property role="3clFbU" value="true" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="gl6BB" id="5W7E4fV0XSU" role="1bW2Oz">
                      <property role="TrG5h" value="r" />
                      <node concept="2jxLKc" id="5W7E4fV0XSV" role="1tU5fm" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3zZkjj" id="1dKJ6hCbyKP" role="2OqNvi">
                <node concept="1bVj0M" id="1dKJ6hCbyKQ" role="23t8la">
                  <node concept="3clFbS" id="1dKJ6hCbyKR" role="1bW5cS">
                    <node concept="3clFbF" id="1dKJ6hCbyKU" role="3cqZAp">
                      <node concept="22lmx$" id="SERxxVOIJd" role="3clFbG">
                        <node concept="3clFbC" id="SERxxVORTX" role="3uHU7w">
                          <node concept="Rm8GO" id="SERxxVPeAm" role="3uHU7w">
                            <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                            <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                          </node>
                          <node concept="37vLTw" id="SERxxVORkZ" role="3uHU7B">
                            <ref role="3cqZAo" node="5W7E4fV0XSW" resolve="st" />
                          </node>
                        </node>
                        <node concept="3clFbC" id="SERxxVOcIt" role="3uHU7B">
                          <node concept="37vLTw" id="2BHiRxglThx" role="3uHU7B">
                            <ref role="3cqZAo" node="5W7E4fV0XSW" resolve="st" />
                          </node>
                          <node concept="Rm8GO" id="SERxxVOzcs" role="3uHU7w">
                            <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                            <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="gl6BB" id="5W7E4fV0XSW" role="1bW2Oz">
                    <property role="TrG5h" value="st" />
                    <node concept="2jxLKc" id="5W7E4fV0XSX" role="1tU5fm" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="34oBXx" id="1dKJ6hCbyLb" role="2OqNvi" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="4sODTkdeyqx" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="1dKJ6hCbyJf" role="jymVt">
      <property role="TrG5h" value="getGitRoots" />
      <node concept="3clFbS" id="1dKJ6hCbyJh" role="3clF47">
        <node concept="3cpWs8" id="1dKJ6hCbyJm" role="3cqZAp">
          <node concept="3cpWsn" id="1dKJ6hCbyJn" role="3cpWs9">
            <property role="TrG5h" value="allRoots" />
            <node concept="10Q1$e" id="1dKJ6hCbyJo" role="1tU5fm">
              <node concept="3uibUv" id="1dKJ6hCbyJp" role="10Q1$1">
                <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
              </node>
            </node>
            <node concept="2OqwBi" id="1dKJ6hCbyJq" role="33vP2m">
              <node concept="liA8E" id="1dKJ6hCbyJv" role="2OqNvi">
                <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getAllVcsRoots()" resolve="getAllVcsRoots" />
              </node>
              <node concept="2YIFZM" id="1Ctxzt5vB5y" role="2Oq$k0">
                <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getInstance(com.intellij.openapi.project.Project)" resolve="getInstance" />
                <ref role="1Pybhc" to="jlcv:~ProjectLevelVcsManager" resolve="ProjectLevelVcsManager" />
                <node concept="37vLTw" id="1Ctxzt5vCnd" role="37wK5m">
                  <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="1dKJ6hCbyJU" role="3cqZAp">
          <node concept="2OqwBi" id="1dKJ6hCbyJW" role="3cqZAk">
            <node concept="2OqwBi" id="1dKJ6hCbyJX" role="2Oq$k0">
              <node concept="37vLTw" id="3GM_nagTwwJ" role="2Oq$k0">
                <ref role="3cqZAo" node="1dKJ6hCbyJn" resolve="allRoots" />
              </node>
              <node concept="39bAoz" id="1dKJ6hCbyJZ" role="2OqNvi" />
            </node>
            <node concept="3zZkjj" id="1dKJ6hCbyK0" role="2OqNvi">
              <node concept="1bVj0M" id="1dKJ6hCbyK1" role="23t8la">
                <node concept="3clFbS" id="1dKJ6hCbyK2" role="1bW5cS">
                  <node concept="3clFbF" id="1dKJ6hCbyK3" role="3cqZAp">
                    <node concept="2OqwBi" id="1dKJ6hCbyK4" role="3clFbG">
                      <node concept="Xl_RD" id="1dKJ6hCbyK5" role="2Oq$k0">
                        <property role="Xl_RC" value="Git" />
                      </node>
                      <node concept="liA8E" id="1dKJ6hCbyK6" role="2OqNvi">
                        <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                        <node concept="2EnYce" id="5wa1y8txeFY" role="37wK5m">
                          <node concept="liA8E" id="5wa1y8txhDS" role="2OqNvi">
                            <ref role="37wK5l" to="jlcv:~AbstractVcs.getName()" resolve="getName" />
                          </node>
                          <node concept="2OqwBi" id="1dKJ6hCbyK8" role="2Oq$k0">
                            <node concept="liA8E" id="46_v$3HTF9T" role="2OqNvi">
                              <ref role="37wK5l" to="jlcv:~VcsRoot.getVcs()" resolve="getVcs" />
                            </node>
                            <node concept="37vLTw" id="2BHiRxglway" role="2Oq$k0">
                              <ref role="3cqZAo" node="5W7E4fV0XSY" resolve="root" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="gl6BB" id="5W7E4fV0XSY" role="1bW2Oz">
                  <property role="TrG5h" value="root" />
                  <node concept="2jxLKc" id="5W7E4fV0XSZ" role="1tU5fm" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="1dKJ6hCbyJi" role="1B3o_S" />
      <node concept="A3Dl8" id="1dKJ6hCbyJQ" role="3clF45">
        <node concept="3uibUv" id="1dKJ6hCbyJR" role="A3Ik2">
          <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="1crbmp8Oh_L" role="jymVt">
      <property role="TrG5h" value="installForRoots" />
      <property role="DiZV1" value="false" />
      <node concept="37vLTG" id="6eynC1jZD$6" role="3clF46">
        <property role="TrG5h" value="roots" />
        <node concept="A3Dl8" id="6eynC1jZD$8" role="1tU5fm">
          <node concept="3uibUv" id="6eynC1jZD$9" role="A3Ik2">
            <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
          </node>
        </node>
      </node>
      <node concept="3uibUv" id="1crbmp8O$pq" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3clFbS" id="vM_ZBYY$fu" role="3clF47">
        <node concept="3cpWs8" id="1crbmp8O$pn" role="3cqZAp">
          <node concept="3cpWsn" id="1crbmp8O$po" role="3cpWs9">
            <property role="TrG5h" value="updated" />
            <node concept="10Oyi0" id="1crbmp8O$pp" role="1tU5fm" />
            <node concept="3cmrfG" id="1crbmp8O$ps" role="33vP2m">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="1crbmp8O$pu" role="3cqZAp">
          <node concept="3cpWsn" id="1crbmp8O$pv" role="3cpWs9">
            <property role="TrG5h" value="failed" />
            <node concept="10Oyi0" id="1crbmp8O$pw" role="1tU5fm" />
            <node concept="3cmrfG" id="1crbmp8O$py" role="33vP2m">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
        <node concept="2Gpval" id="1crbmp8O$oU" role="3cqZAp">
          <node concept="2GrKxI" id="1crbmp8O$oV" role="2Gsz3X">
            <property role="TrG5h" value="root" />
          </node>
          <node concept="3clFbS" id="1crbmp8O$oX" role="2LFqv$">
            <node concept="3clFbJ" id="1crbmp8O$pd" role="3cqZAp">
              <node concept="3clFbS" id="1crbmp8O$pe" role="3clFbx">
                <node concept="3clFbF" id="1crbmp8O$pf" role="3cqZAp">
                  <node concept="3uNrnE" id="1crbmp8O$p$" role="3clFbG">
                    <node concept="37vLTw" id="3GM_nagTrR_" role="2$L3a6">
                      <ref role="3cqZAo" node="1crbmp8O$po" resolve="updated" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbC" id="1crbmp8O$pC" role="3clFbw">
                <node concept="Rm8GO" id="1crbmp8O$pG" role="3uHU7w">
                  <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
                <node concept="1rXfSq" id="4hiugqyswFN" role="3uHU7B">
                  <ref role="37wK5l" node="5vvH8dSUfbQ" resolve="installForRootInWrite" />
                  <node concept="2OqwBi" id="1crbmp8O$pi" role="37wK5m">
                    <node concept="liA8E" id="46_v$3HTI2e" role="2OqNvi">
                      <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                    </node>
                    <node concept="2GrUjf" id="1crbmp8O$pj" role="2Oq$k0">
                      <ref role="2Gs0qQ" node="1crbmp8O$oV" resolve="root" />
                    </node>
                  </node>
                  <node concept="3clFbT" id="1crbmp8O$pl" role="37wK5m">
                    <property role="3clFbU" value="false" />
                  </node>
                </node>
              </node>
              <node concept="9aQIb" id="1crbmp8O$pA" role="9aQIa">
                <node concept="3clFbS" id="1crbmp8O$pB" role="9aQI4">
                  <node concept="3clFbF" id="1crbmp8O$pH" role="3cqZAp">
                    <node concept="3uNrnE" id="1crbmp8O$pN" role="3clFbG">
                      <node concept="37vLTw" id="3GM_nagT_uO" role="2$L3a6">
                        <ref role="3cqZAo" node="1crbmp8O$pv" resolve="failed" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="2BHiRxgma1a" role="2GsD0m">
            <ref role="3cqZAo" node="6eynC1jZD$6" resolve="roots" />
          </node>
        </node>
        <node concept="3clFbJ" id="6MusXvYLx08" role="3cqZAp">
          <node concept="3clFbS" id="6MusXvYLx09" role="3clFbx">
            <node concept="3clFbF" id="vM_ZBYY$ge" role="3cqZAp">
              <node concept="2YIFZM" id="vM_ZBYY$gf" role="3clFbG">
                <ref role="37wK5l" to="jkm4:~Messages.showInfoMessage(com.intellij.openapi.project.Project,java.lang.String,java.lang.String)" resolve="showInfoMessage" />
                <ref role="1Pybhc" to="jkm4:~Messages" resolve="Messages" />
                <node concept="37vLTw" id="2BHiRxeujsf" role="37wK5m">
                  <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                </node>
                <node concept="3cpWs3" id="vM_ZBYY$gh" role="37wK5m">
                  <node concept="Xl_RD" id="vM_ZBYY$gi" role="3uHU7B">
                    <property role="Xl_RC" value="Successfully updated attributes for " />
                  </node>
                  <node concept="2YIFZM" id="6MusXvYLx03" role="3uHU7w">
                    <ref role="37wK5l" to="18ew:~NameUtil.formatNumericalString(int,java.lang.String)" resolve="formatNumericalString" />
                    <ref role="1Pybhc" to="18ew:~NameUtil" resolve="NameUtil" />
                    <node concept="37vLTw" id="3GM_nagT$zr" role="37wK5m">
                      <ref role="3cqZAo" node="1crbmp8O$po" resolve="updated" />
                    </node>
                    <node concept="Xl_RD" id="6MusXvYLx06" role="37wK5m">
                      <property role="Xl_RC" value="Git root" />
                    </node>
                  </node>
                </node>
                <node concept="Xl_RD" id="vM_ZBYY$gk" role="37wK5m">
                  <property role="Xl_RC" value="Attributes" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3y3z36" id="6MusXvYLx0d" role="3clFbw">
            <node concept="3cmrfG" id="6MusXvYLx0g" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
            <node concept="37vLTw" id="3GM_nagTx9T" role="3uHU7B">
              <ref role="3cqZAo" node="1crbmp8O$po" resolve="updated" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="1crbmp8O$pR" role="3cqZAp">
          <node concept="3clFbS" id="1crbmp8O$pS" role="3clFbx">
            <node concept="3cpWs6" id="1crbmp8O$q0" role="3cqZAp">
              <node concept="Rm8GO" id="1crbmp8O$q5" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3clFbC" id="1crbmp8O$pW" role="3clFbw">
            <node concept="3cmrfG" id="1crbmp8O$pZ" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
            <node concept="37vLTw" id="3GM_nagTwc8" role="3uHU7B">
              <ref role="3cqZAo" node="1crbmp8O$pv" resolve="failed" />
            </node>
          </node>
          <node concept="9aQIb" id="1crbmp8O$q6" role="9aQIa">
            <node concept="3clFbS" id="1crbmp8O$q7" role="9aQI4">
              <node concept="3cpWs6" id="1crbmp8O$q8" role="3cqZAp">
                <node concept="Rm8GO" id="1crbmp8O$qb" role="3cqZAk">
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="1crbmp8Oh_W" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="4sODTkdevt$" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getActionTitle" />
      <node concept="17QB3L" id="4sODTkdevt_" role="3clF45" />
      <node concept="3Tm1VV" id="4sODTkdevtA" role="1B3o_S" />
      <node concept="3clFbS" id="4sODTkdevtB" role="3clF47">
        <node concept="3clFbF" id="4sODTkdevtC" role="3cqZAp">
          <node concept="3cpWs3" id="4sODTkdevtD" role="3clFbG">
            <node concept="Xl_RD" id="4sODTkdevtE" role="3uHU7w">
              <property role="Xl_RC" value="  (.gitattributes)" />
            </node>
            <node concept="3cpWs3" id="4sODTkdevtF" role="3uHU7B">
              <node concept="Xl_RD" id="4sODTkdevtG" role="3uHU7B">
                <property role="Xl_RC" value="Git file attributes for " />
              </node>
              <node concept="2YIFZM" id="4sODTkdevtH" role="3uHU7w">
                <ref role="37wK5l" to="18ew:~NameUtil.formatNumericalString(int,java.lang.String)" resolve="formatNumericalString" />
                <ref role="1Pybhc" to="18ew:~NameUtil" resolve="NameUtil" />
                <node concept="1rXfSq" id="4hiugqyyXhB" role="37wK5m">
                  <ref role="37wK5l" node="1dKJ6hCbyJb" resolve="getRootsToInstall" />
                </node>
                <node concept="Xl_RD" id="4sODTkdevtL" role="37wK5m">
                  <property role="Xl_RC" value="repository" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_S7kj" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="63ZcAL22crS" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getAffectedVcsName" />
      <node concept="17QB3L" id="63ZcAL22cs1" role="3clF45" />
      <node concept="3Tm1VV" id="63ZcAL22crU" role="1B3o_S" />
      <node concept="3clFbS" id="63ZcAL22crV" role="3clF47">
        <node concept="3clFbF" id="63ZcAL22crZ" role="3cqZAp">
          <node concept="Xl_RD" id="63ZcAL22cs0" role="3clFbG">
            <property role="Xl_RC" value="Git" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_S7kl" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="2YIFZL" id="5vvH8dSUfbQ" role="jymVt">
      <property role="TrG5h" value="installForRootInWrite" />
      <property role="od$2w" value="false" />
      <property role="DiZV1" value="false" />
      <property role="2aFKle" value="false" />
      <node concept="3clFbS" id="5vvH8dSUfbT" role="3clF47">
        <node concept="3clFbJ" id="5vvH8dSVZUj" role="3cqZAp">
          <node concept="3clFbS" id="5vvH8dSVZUl" role="3clFbx">
            <node concept="3cpWs6" id="5vvH8dSW2XR" role="3cqZAp">
              <node concept="1rXfSq" id="5vvH8dSW2XS" role="3cqZAk">
                <ref role="37wK5l" node="vM_ZBYYySe" resolve="installForRoot" />
                <node concept="37vLTw" id="5vvH8dSW2XT" role="37wK5m">
                  <ref role="3cqZAo" node="5vvH8dSUh6_" resolve="vcsRootPath" />
                </node>
                <node concept="37vLTw" id="5vvH8dSW2XU" role="37wK5m">
                  <ref role="3cqZAo" node="5vvH8dSUhy_" resolve="dryRun" />
                </node>
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="5vvH8dSW1vU" role="3clFbw">
            <ref role="3cqZAo" node="5vvH8dSUhy_" resolve="dryRun" />
          </node>
          <node concept="9aQIb" id="5vvH8dSW4QH" role="9aQIa">
            <node concept="3clFbS" id="5vvH8dSW4QI" role="9aQI4">
              <node concept="3cpWs8" id="7dM7P9ImWqo" role="3cqZAp">
                <node concept="3cpWsn" id="7dM7P9ImWqp" role="3cpWs9">
                  <property role="TrG5h" value="function" />
                  <node concept="3uibUv" id="7dM7P9ImZXK" role="1tU5fm">
                    <ref role="3uigEE" to="zn9m:~Computable" resolve="Computable" />
                    <node concept="3uibUv" id="7dM7P9In2PE" role="11_B2D">
                      <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    </node>
                  </node>
                  <node concept="1bVj0M" id="7dM7P9ImWqq" role="33vP2m">
                    <node concept="3clFbS" id="7dM7P9ImWqr" role="1bW5cS">
                      <node concept="3clFbF" id="7dM7P9ImWqs" role="3cqZAp">
                        <node concept="1rXfSq" id="7dM7P9ImWqt" role="3clFbG">
                          <ref role="37wK5l" node="vM_ZBYYySe" resolve="installForRoot" />
                          <node concept="37vLTw" id="7dM7P9ImWqu" role="37wK5m">
                            <ref role="3cqZAo" node="5vvH8dSUh6_" resolve="vcsRootPath" />
                          </node>
                          <node concept="37vLTw" id="7dM7P9ImWqv" role="37wK5m">
                            <ref role="3cqZAo" node="5vvH8dSUhy_" resolve="dryRun" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="5vvH8dSULC3" role="3cqZAp">
                <node concept="2OqwBi" id="5vvH8dSUO_A" role="3cqZAk">
                  <node concept="liA8E" id="5vvH8dSUO_C" role="2OqNvi">
                    <ref role="37wK5l" to="bd8o:~Application.runWriteAction(com.intellij.openapi.util.Computable)" resolve="runWriteAction" />
                    <node concept="37vLTw" id="7dM7P9ImWqw" role="37wK5m">
                      <ref role="3cqZAo" node="7dM7P9ImWqp" resolve="function" />
                    </node>
                  </node>
                  <node concept="2YIFZM" id="6pjhMZUR2fl" role="2Oq$k0">
                    <ref role="37wK5l" to="bd8o:~ApplicationManager.getApplication()" resolve="getApplication" />
                    <ref role="1Pybhc" to="bd8o:~ApplicationManager" resolve="ApplicationManager" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="5vvH8dSUdg5" role="1B3o_S" />
      <node concept="3uibUv" id="5vvH8dSUf44" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="37vLTG" id="5vvH8dSUh6_" role="3clF46">
        <property role="TrG5h" value="vcsRootPath" />
        <node concept="3uibUv" id="5vvH8dSUh6$" role="1tU5fm">
          <ref role="3uigEE" to="jlff:~VirtualFile" resolve="VirtualFile" />
        </node>
      </node>
      <node concept="37vLTG" id="5vvH8dSUhy_" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="5vvH8dSUhI9" role="1tU5fm" />
      </node>
      <node concept="2AHcQZ" id="5vvH8dSUWPh" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
    </node>
    <node concept="2YIFZL" id="vM_ZBYYySe" role="jymVt">
      <property role="TrG5h" value="installForRoot" />
      <node concept="37vLTG" id="vM_ZBYYySf" role="3clF46">
        <property role="TrG5h" value="vcsRootPath" />
        <node concept="3uibUv" id="vM_ZBYYySg" role="1tU5fm">
          <ref role="3uigEE" to="jlff:~VirtualFile" resolve="VirtualFile" />
        </node>
      </node>
      <node concept="37vLTG" id="vM_ZBYYySh" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="vM_ZBYYySi" role="1tU5fm" />
      </node>
      <node concept="3uibUv" id="1crbmp8OhB5" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3Tm6S6" id="vM_ZBYYzAm" role="1B3o_S" />
      <node concept="3clFbS" id="vM_ZBYYySl" role="3clF47">
        <node concept="3cpWs8" id="vM_ZBYYySm" role="3cqZAp">
          <node concept="3cpWsn" id="vM_ZBYYySn" role="3cpWs9">
            <property role="TrG5h" value="attributesFile" />
            <node concept="3uibUv" id="vM_ZBYYySo" role="1tU5fm">
              <ref role="3uigEE" to="jlff:~VirtualFile" resolve="VirtualFile" />
            </node>
            <node concept="2OqwBi" id="vM_ZBYYySp" role="33vP2m">
              <node concept="37vLTw" id="2BHiRxgm6dA" role="2Oq$k0">
                <ref role="3cqZAo" node="vM_ZBYYySf" resolve="vcsRootPath" />
              </node>
              <node concept="liA8E" id="vM_ZBYYySr" role="2OqNvi">
                <ref role="37wK5l" to="jlff:~VirtualFile.findChild(java.lang.String)" resolve="findChild" />
                <node concept="37vLTw" id="2BHiRxeohab" role="37wK5m">
                  <ref role="3cqZAo" node="nN$kLwgV7i" resolve="ATTRIBUTES_FILE" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="vM_ZBYYySt" role="3cqZAp">
          <node concept="3clFbS" id="vM_ZBYYySu" role="3clFbx">
            <node concept="3cpWs6" id="1crbmp8OhB8" role="3cqZAp">
              <node concept="Rm8GO" id="1crbmp8OhBb" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="1Wc70l" id="nN$kLwgV6J" role="3clFbw">
            <node concept="3y3z36" id="nN$kLwgV6V" role="3uHU7B">
              <node concept="10Nm6u" id="nN$kLwgV6Y" role="3uHU7w" />
              <node concept="37vLTw" id="3GM_nagTBh4" role="3uHU7B">
                <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
              </node>
            </node>
            <node concept="2OqwBi" id="nN$kLwgV6u" role="3uHU7w">
              <node concept="37vLTw" id="3GM_nagTsF_" role="2Oq$k0">
                <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
              </node>
              <node concept="liA8E" id="nN$kLwgV6w" role="2OqNvi">
                <ref role="37wK5l" to="jlff:~VirtualFile.isDirectory()" resolve="isDirectory" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="nN$kLwgV7C" role="3cqZAp">
          <node concept="3clFbS" id="nN$kLwgV7D" role="1zxBo7">
            <node concept="3clFbJ" id="nN$kLwgV6y" role="3cqZAp">
              <node concept="3clFbS" id="nN$kLwgV6z" role="3clFbx">
                <node concept="3clFbJ" id="1crbmp8OhBe" role="3cqZAp">
                  <node concept="3clFbS" id="1crbmp8OhBf" role="3clFbx">
                    <node concept="3cpWs6" id="1crbmp8OhBj" role="3cqZAp">
                      <node concept="Rm8GO" id="1crbmp8OhBm" role="3cqZAk">
                        <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                        <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                      </node>
                    </node>
                  </node>
                  <node concept="37vLTw" id="2BHiRxgmgnX" role="3clFbw">
                    <ref role="3cqZAo" node="vM_ZBYYySh" resolve="dryRun" />
                  </node>
                </node>
                <node concept="3clFbF" id="nN$kLwgV7a" role="3cqZAp">
                  <node concept="37vLTI" id="nN$kLwgV7w" role="3clFbG">
                    <node concept="37vLTw" id="3GM_nagTAGj" role="37vLTJ">
                      <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
                    </node>
                    <node concept="2OqwBi" id="nN$kLwgV7z" role="37vLTx">
                      <node concept="37vLTw" id="2BHiRxgmwW9" role="2Oq$k0">
                        <ref role="3cqZAo" node="vM_ZBYYySf" resolve="vcsRootPath" />
                      </node>
                      <node concept="liA8E" id="nN$kLwgV7_" role="2OqNvi">
                        <ref role="37wK5l" to="jlff:~VirtualFile.createChildData(java.lang.Object,java.lang.String)" resolve="createChildData" />
                        <node concept="3VsKOn" id="4QyrS$XomlD" role="37wK5m">
                          <ref role="3VsUkX" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
                        </node>
                        <node concept="37vLTw" id="2BHiRxeor$f" role="37wK5m">
                          <ref role="3cqZAo" node="nN$kLwgV7i" resolve="ATTRIBUTES_FILE" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="22lmx$" id="nN$kLwgV6F" role="3clFbw">
                <node concept="3fqX7Q" id="6MusXvYLyHV" role="3uHU7w">
                  <node concept="2OqwBi" id="nN$kLwgV6Z" role="3fr31v">
                    <node concept="37vLTw" id="3GM_nagTuv0" role="2Oq$k0">
                      <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
                    </node>
                    <node concept="liA8E" id="nN$kLwgV73" role="2OqNvi">
                      <ref role="37wK5l" to="jlff:~VirtualFile.exists()" resolve="exists" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbC" id="nN$kLwgV6B" role="3uHU7B">
                  <node concept="37vLTw" id="3GM_nagTsqQ" role="3uHU7B">
                    <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
                  </node>
                  <node concept="10Nm6u" id="nN$kLwgV6E" role="3uHU7w" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="nN$kLwgVaQ" role="3cqZAp">
              <node concept="3cpWsn" id="nN$kLwgVaR" role="3cpWs9">
                <property role="TrG5h" value="lines" />
                <node concept="_YKpA" id="nN$kLwgVaS" role="1tU5fm">
                  <node concept="17QB3L" id="nN$kLwgVaT" role="_ZDj9" />
                </node>
                <node concept="2YIFZM" id="nN$kLwgVaY" role="33vP2m">
                  <ref role="37wK5l" to="unno:4Lyu3ZyPncJ" resolve="readLines" />
                  <ref role="1Pybhc" to="unno:4Lyu3ZyPncf" resolve="StringsIO" />
                  <node concept="2OqwBi" id="nN$kLwgVaZ" role="37wK5m">
                    <node concept="37vLTw" id="3GM_nagTzeD" role="2Oq$k0">
                      <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
                    </node>
                    <node concept="liA8E" id="nN$kLwgVb1" role="2OqNvi">
                      <ref role="37wK5l" to="jlff:~VirtualFile.getInputStream()" resolve="getInputStream" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbH" id="nN$kLwgVb2" role="3cqZAp" />
            <node concept="3clFbJ" id="vM_ZBYYyTx" role="3cqZAp">
              <node concept="3clFbS" id="vM_ZBYYyTy" role="3clFbx">
                <node concept="3cpWs6" id="1crbmp8OhCi" role="3cqZAp">
                  <node concept="Rm8GO" id="1crbmp8O$ln" role="3cqZAk">
                    <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  </node>
                </node>
              </node>
              <node concept="1Wc70l" id="7zbsrrwMCZp" role="3clFbw">
                <node concept="2OqwBi" id="7zbsrrwMCZq" role="3uHU7w">
                  <node concept="2OqwBi" id="7zbsrrwMCZr" role="2Oq$k0">
                    <node concept="10M0yZ" id="7zbsrrwMCZs" role="2Oq$k0">
                      <ref role="1PxDUh" to="4gyo:2TzypFyLPSe" resolve="FileType" />
                      <ref role="3cqZAo" to="4gyo:7zbsrrwnZBa" resolve="BY_EXT" />
                    </node>
                    <node concept="39bAoz" id="7zbsrrwMCZt" role="2OqNvi" />
                  </node>
                  <node concept="2HxqBE" id="7zbsrrwMCZu" role="2OqNvi">
                    <node concept="1bVj0M" id="7zbsrrwMCZv" role="23t8la">
                      <node concept="3clFbS" id="7zbsrrwMCZw" role="1bW5cS">
                        <node concept="3clFbF" id="7zbsrrwMCZx" role="3cqZAp">
                          <node concept="2OqwBi" id="7zbsrrwMCZy" role="3clFbG">
                            <node concept="37vLTw" id="7zbsrrwMCZz" role="2Oq$k0">
                              <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                            </node>
                            <node concept="2HwmR7" id="7zbsrrwMCZ$" role="2OqNvi">
                              <node concept="1bVj0M" id="7zbsrrwMCZ_" role="23t8la">
                                <node concept="3clFbS" id="7zbsrrwMCZA" role="1bW5cS">
                                  <node concept="3clFbF" id="7zbsrrwMCZB" role="3cqZAp">
                                    <node concept="2OqwBi" id="7zbsrrwMCZC" role="3clFbG">
                                      <node concept="37vLTw" id="7zbsrrwMCZD" role="2Oq$k0">
                                        <ref role="3cqZAo" node="5W7E4fV0XT0" resolve="line" />
                                      </node>
                                      <node concept="liA8E" id="7zbsrrwMCZE" role="2OqNvi">
                                        <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                                        <node concept="3cpWs3" id="7zbsrrwMCZF" role="37wK5m">
                                          <node concept="Xl_RD" id="7zbsrrwMCZG" role="3uHU7w">
                                            <property role="Xl_RC" value="\\s.*merge=mps\\s*" />
                                          </node>
                                          <node concept="3cpWs3" id="7zbsrrwMCZH" role="3uHU7B">
                                            <node concept="Xl_RD" id="7zbsrrwMCZI" role="3uHU7B">
                                              <property role="Xl_RC" value="\\s*\\*\\." />
                                            </node>
                                            <node concept="2OqwBi" id="4EZjzAVx8HC" role="3uHU7w">
                                              <node concept="37vLTw" id="7zbsrrwMCZJ" role="2Oq$k0">
                                                <ref role="3cqZAo" node="5W7E4fV0XT2" resolve="ext" />
                                              </node>
                                              <node concept="liA8E" id="4EZjzAVxluf" role="2OqNvi">
                                                <ref role="37wK5l" to="4gyo:2TzypFyLPVl" resolve="getSuffix" />
                                              </node>
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                </node>
                                <node concept="gl6BB" id="5W7E4fV0XT0" role="1bW2Oz">
                                  <property role="TrG5h" value="line" />
                                  <node concept="2jxLKc" id="5W7E4fV0XT1" role="1tU5fm" />
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="gl6BB" id="5W7E4fV0XT2" role="1bW2Oz">
                        <property role="TrG5h" value="ext" />
                        <node concept="2jxLKc" id="5W7E4fV0XT3" role="1tU5fm" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="2OqwBi" id="7zbsrrwMCZO" role="3uHU7B">
                  <node concept="2OqwBi" id="7zbsrrwMCZP" role="2Oq$k0">
                    <node concept="10M0yZ" id="7zbsrrwMCZQ" role="2Oq$k0">
                      <ref role="1PxDUh" to="4gyo:2TzypFyLPSe" resolve="FileType" />
                      <ref role="3cqZAo" to="4gyo:7zbsrrwmukf" resolve="BY_NAME" />
                    </node>
                    <node concept="39bAoz" id="7zbsrrwMCZR" role="2OqNvi" />
                  </node>
                  <node concept="2HxqBE" id="7zbsrrwMCZS" role="2OqNvi">
                    <node concept="1bVj0M" id="7zbsrrwMCZT" role="23t8la">
                      <node concept="3clFbS" id="7zbsrrwMCZU" role="1bW5cS">
                        <node concept="3clFbF" id="7zbsrrwMCZV" role="3cqZAp">
                          <node concept="2OqwBi" id="7zbsrrwMCZW" role="3clFbG">
                            <node concept="37vLTw" id="7zbsrrwMCZX" role="2Oq$k0">
                              <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                            </node>
                            <node concept="2HwmR7" id="7zbsrrwMCZY" role="2OqNvi">
                              <node concept="1bVj0M" id="7zbsrrwMCZZ" role="23t8la">
                                <node concept="3clFbS" id="7zbsrrwMD00" role="1bW5cS">
                                  <node concept="3clFbF" id="7zbsrrwMD01" role="3cqZAp">
                                    <node concept="2OqwBi" id="7zbsrrwMD02" role="3clFbG">
                                      <node concept="37vLTw" id="7zbsrrwMD03" role="2Oq$k0">
                                        <ref role="3cqZAo" node="5W7E4fV0XT4" resolve="line" />
                                      </node>
                                      <node concept="liA8E" id="7zbsrrwMD04" role="2OqNvi">
                                        <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                                        <node concept="3cpWs3" id="7zbsrrwMD05" role="37wK5m">
                                          <node concept="Xl_RD" id="7zbsrrwMD06" role="3uHU7w">
                                            <property role="Xl_RC" value="\\s.*merge=mps\\s*" />
                                          </node>
                                          <node concept="3cpWs3" id="7zbsrrwMD07" role="3uHU7B">
                                            <node concept="Xl_RD" id="7zbsrrwMD08" role="3uHU7B">
                                              <property role="Xl_RC" value="\\s*" />
                                            </node>
                                            <node concept="2OqwBi" id="4GH5thxp$TN" role="3uHU7w">
                                              <node concept="2OqwBi" id="4EZjzAVwGjM" role="2Oq$k0">
                                                <node concept="37vLTw" id="7zbsrrwMD09" role="2Oq$k0">
                                                  <ref role="3cqZAo" node="5W7E4fV0XT6" resolve="fname" />
                                                </node>
                                                <node concept="liA8E" id="4EZjzAVwYoR" role="2OqNvi">
                                                  <ref role="37wK5l" to="4gyo:2TzypFyLPVl" resolve="getSuffix" />
                                                </node>
                                              </node>
                                              <node concept="liA8E" id="4GH5thxpKGe" role="2OqNvi">
                                                <ref role="37wK5l" to="wyt6:~String.replace(java.lang.CharSequence,java.lang.CharSequence)" resolve="replace" />
                                                <node concept="Xl_RD" id="4GH5thxrdUa" role="37wK5m">
                                                  <property role="Xl_RC" value="." />
                                                </node>
                                                <node concept="Xl_RD" id="4GH5thxrJMJ" role="37wK5m">
                                                  <property role="Xl_RC" value="\\." />
                                                </node>
                                              </node>
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                </node>
                                <node concept="gl6BB" id="5W7E4fV0XT4" role="1bW2Oz">
                                  <property role="TrG5h" value="line" />
                                  <node concept="2jxLKc" id="5W7E4fV0XT5" role="1tU5fm" />
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="gl6BB" id="5W7E4fV0XT6" role="1bW2Oz">
                        <property role="TrG5h" value="fname" />
                        <node concept="2jxLKc" id="5W7E4fV0XT7" role="1tU5fm" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbH" id="7zbsrrwBKY4" role="3cqZAp" />
            <node concept="2Gpval" id="7zbsrrwOJy8" role="3cqZAp">
              <node concept="2GrKxI" id="7zbsrrwOJy9" role="2Gsz3X">
                <property role="TrG5h" value="fname" />
              </node>
              <node concept="10M0yZ" id="7zbsrrwPcgL" role="2GsD0m">
                <ref role="1PxDUh" to="4gyo:2TzypFyLPSe" resolve="FileType" />
                <ref role="3cqZAo" to="4gyo:7zbsrrwmukf" resolve="BY_NAME" />
              </node>
              <node concept="3clFbS" id="7zbsrrwOJya" role="2LFqv$">
                <node concept="3cpWs8" id="7zbsrrwOJyb" role="3cqZAp">
                  <node concept="3cpWsn" id="7zbsrrwOJyc" role="3cpWs9">
                    <property role="TrG5h" value="addNew" />
                    <node concept="10P_77" id="7zbsrrwOJyd" role="1tU5fm" />
                    <node concept="3clFbT" id="7zbsrrwOJye" role="33vP2m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
                <node concept="1Dw8fO" id="7zbsrrwOJyf" role="3cqZAp">
                  <node concept="3clFbS" id="7zbsrrwOJyg" role="2LFqv$">
                    <node concept="3clFbJ" id="7zbsrrwOJyh" role="3cqZAp">
                      <node concept="3clFbS" id="7zbsrrwOJyi" role="3clFbx">
                        <node concept="3clFbJ" id="7zbsrrwOJyj" role="3cqZAp">
                          <node concept="3clFbS" id="7zbsrrwOJyk" role="3clFbx">
                            <node concept="3clFbJ" id="7zbsrrwOJyl" role="3cqZAp">
                              <node concept="3clFbS" id="7zbsrrwOJym" role="3clFbx">
                                <node concept="3cpWs6" id="7zbsrrwOJyn" role="3cqZAp">
                                  <node concept="Rm8GO" id="7zbsrrwRjm4" role="3cqZAk">
                                    <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                                  </node>
                                </node>
                              </node>
                              <node concept="37vLTw" id="2BHiRxglrfj" role="3clFbw">
                                <ref role="3cqZAo" node="vM_ZBYYySh" resolve="dryRun" />
                              </node>
                            </node>
                          </node>
                          <node concept="2OqwBi" id="7zbsrrwOJyq" role="3clFbw">
                            <node concept="1y4W85" id="7zbsrrwOJyr" role="2Oq$k0">
                              <node concept="37vLTw" id="3GM_nagTvsh" role="1y58nS">
                                <ref role="3cqZAo" node="7zbsrrwOJyY" resolve="i" />
                              </node>
                              <node concept="37vLTw" id="3GM_nagTvwy" role="1y566C">
                                <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                              </node>
                            </node>
                            <node concept="liA8E" id="7zbsrrwOJyu" role="2OqNvi">
                              <ref role="37wK5l" to="wyt6:~String.contains(java.lang.CharSequence)" resolve="contains" />
                              <node concept="Xl_RD" id="7zbsrrwOJyv" role="37wK5m">
                                <property role="Xl_RC" value="merge=mps" />
                              </node>
                            </node>
                          </node>
                          <node concept="9aQIb" id="7zbsrrwOJyw" role="9aQIa">
                            <node concept="3clFbS" id="7zbsrrwOJyx" role="9aQI4">
                              <node concept="3clFbF" id="7zbsrrwOJyy" role="3cqZAp">
                                <node concept="37vLTI" id="7zbsrrwOJyz" role="3clFbG">
                                  <node concept="3cpWs3" id="7zbsrrwOJy$" role="37vLTx">
                                    <node concept="Xl_RD" id="7zbsrrwOJy_" role="3uHU7w">
                                      <property role="Xl_RC" value=" merge=mps" />
                                    </node>
                                    <node concept="1y4W85" id="7zbsrrwOJyA" role="3uHU7B">
                                      <node concept="37vLTw" id="3GM_nagTsm_" role="1y58nS">
                                        <ref role="3cqZAo" node="7zbsrrwOJyY" resolve="i" />
                                      </node>
                                      <node concept="37vLTw" id="3GM_nagTyHQ" role="1y566C">
                                        <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="1y4W85" id="7zbsrrwOJyD" role="37vLTJ">
                                    <node concept="37vLTw" id="3GM_nagTBOW" role="1y58nS">
                                      <ref role="3cqZAo" node="7zbsrrwOJyY" resolve="i" />
                                    </node>
                                    <node concept="37vLTw" id="3GM_nagT_9P" role="1y566C">
                                      <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="7zbsrrwOJyG" role="3cqZAp">
                          <node concept="37vLTI" id="7zbsrrwOJyH" role="3clFbG">
                            <node concept="3clFbT" id="7zbsrrwOJyI" role="37vLTx" />
                            <node concept="37vLTw" id="3GM_nagTB8F" role="37vLTJ">
                              <ref role="3cqZAo" node="7zbsrrwOJyc" resolve="addNew" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="2OqwBi" id="7zbsrrwOJyK" role="3clFbw">
                        <node concept="1y4W85" id="7zbsrrwOJyL" role="2Oq$k0">
                          <node concept="37vLTw" id="3GM_nagT_YC" role="1y58nS">
                            <ref role="3cqZAo" node="7zbsrrwOJyY" resolve="i" />
                          </node>
                          <node concept="37vLTw" id="3GM_nagTwaR" role="1y566C">
                            <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                          </node>
                        </node>
                        <node concept="liA8E" id="7zbsrrwOJyO" role="2OqNvi">
                          <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                          <node concept="3cpWs3" id="7zbsrrwOJyP" role="37wK5m">
                            <node concept="3cpWs3" id="7zbsrrwOJyQ" role="3uHU7B">
                              <node concept="2OqwBi" id="7HgN48qdQFO" role="3uHU7w">
                                <node concept="2GrUjf" id="7zbsrrwOJyS" role="2Oq$k0">
                                  <ref role="2Gs0qQ" node="7zbsrrwOJy9" resolve="fname" />
                                </node>
                                <node concept="liA8E" id="7HgN48qe7yg" role="2OqNvi">
                                  <ref role="37wK5l" to="4gyo:2TzypFyLPVl" resolve="getSuffix" />
                                </node>
                              </node>
                              <node concept="Xl_RD" id="7zbsrrwOJyW" role="3uHU7B">
                                <property role="Xl_RC" value="\\s*" />
                              </node>
                            </node>
                            <node concept="Xl_RD" id="7zbsrrwOJyX" role="3uHU7w">
                              <property role="Xl_RC" value="\\s.*" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3cpWsn" id="7zbsrrwOJyY" role="1Duv9x">
                    <property role="TrG5h" value="i" />
                    <node concept="10Oyi0" id="7zbsrrwOJyZ" role="1tU5fm" />
                    <node concept="3cmrfG" id="7zbsrrwOJz0" role="33vP2m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                  <node concept="3eOVzh" id="7zbsrrwOJz1" role="1Dwp0S">
                    <node concept="2OqwBi" id="7zbsrrwOJz2" role="3uHU7w">
                      <node concept="37vLTw" id="3GM_nagTtFn" role="2Oq$k0">
                        <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                      </node>
                      <node concept="34oBXx" id="7zbsrrwOJz4" role="2OqNvi" />
                    </node>
                    <node concept="37vLTw" id="3GM_nagTAJy" role="3uHU7B">
                      <ref role="3cqZAo" node="7zbsrrwOJyY" resolve="i" />
                    </node>
                  </node>
                  <node concept="3uNrnE" id="7zbsrrwOJz6" role="1Dwrff">
                    <node concept="37vLTw" id="3GM_nagT$n4" role="2$L3a6">
                      <ref role="3cqZAo" node="7zbsrrwOJyY" resolve="i" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbJ" id="7zbsrrwOJz8" role="3cqZAp">
                  <node concept="3clFbS" id="7zbsrrwOJz9" role="3clFbx">
                    <node concept="3clFbF" id="7zbsrrwOJza" role="3cqZAp">
                      <node concept="2OqwBi" id="7zbsrrwOJzb" role="3clFbG">
                        <node concept="37vLTw" id="3GM_nagTziw" role="2Oq$k0">
                          <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                        </node>
                        <node concept="TSZUe" id="7zbsrrwOJzd" role="2OqNvi">
                          <node concept="3cpWs3" id="7zbsrrwOJze" role="25WWJ7">
                            <node concept="Xl_RD" id="7zbsrrwOJzf" role="3uHU7w">
                              <property role="Xl_RC" value=" text merge=mps" />
                            </node>
                            <node concept="2OqwBi" id="7HgN48qeluf" role="3uHU7B">
                              <node concept="2GrUjf" id="7zbsrrwOJzg" role="2Oq$k0">
                                <ref role="2Gs0qQ" node="7zbsrrwOJy9" resolve="fname" />
                              </node>
                              <node concept="liA8E" id="7HgN48qe_UM" role="2OqNvi">
                                <ref role="37wK5l" to="4gyo:2TzypFyLPVl" resolve="getSuffix" />
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="37vLTw" id="3GM_nagT_gB" role="3clFbw">
                    <ref role="3cqZAo" node="7zbsrrwOJyc" resolve="addNew" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="2Gpval" id="nN$kLwgVbi" role="3cqZAp">
              <node concept="2GrKxI" id="nN$kLwgVbj" role="2Gsz3X">
                <property role="TrG5h" value="ext" />
              </node>
              <node concept="10M0yZ" id="7zbsrrwRxQb" role="2GsD0m">
                <ref role="1PxDUh" to="4gyo:2TzypFyLPSe" resolve="FileType" />
                <ref role="3cqZAo" to="4gyo:7zbsrrwnZBa" resolve="BY_EXT" />
              </node>
              <node concept="3clFbS" id="nN$kLwgVbl" role="2LFqv$">
                <node concept="3cpWs8" id="vM_ZBYYyU3" role="3cqZAp">
                  <node concept="3cpWsn" id="vM_ZBYYyU4" role="3cpWs9">
                    <property role="TrG5h" value="addNew" />
                    <node concept="10P_77" id="vM_ZBYYyU5" role="1tU5fm" />
                    <node concept="3clFbT" id="vM_ZBYYyU6" role="33vP2m">
                      <property role="3clFbU" value="true" />
                    </node>
                  </node>
                </node>
                <node concept="1Dw8fO" id="vM_ZBYYyU7" role="3cqZAp">
                  <node concept="3clFbS" id="vM_ZBYYyU8" role="2LFqv$">
                    <node concept="3clFbJ" id="vM_ZBYYyU9" role="3cqZAp">
                      <node concept="3clFbS" id="vM_ZBYYyUa" role="3clFbx">
                        <node concept="3clFbJ" id="1crbmp8O$ly" role="3cqZAp">
                          <node concept="3clFbS" id="1crbmp8O$lz" role="3clFbx">
                            <node concept="3clFbJ" id="1crbmp8O$lS" role="3cqZAp">
                              <node concept="3clFbS" id="1crbmp8O$lT" role="3clFbx">
                                <node concept="3cpWs6" id="1crbmp8O$lX" role="3cqZAp">
                                  <node concept="Rm8GO" id="1crbmp8O$m0" role="3cqZAk">
                                    <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                                  </node>
                                </node>
                              </node>
                              <node concept="37vLTw" id="2BHiRxgm_oY" role="3clFbw">
                                <ref role="3cqZAo" node="vM_ZBYYySh" resolve="dryRun" />
                              </node>
                            </node>
                          </node>
                          <node concept="2OqwBi" id="1crbmp8O$lA" role="3clFbw">
                            <node concept="1y4W85" id="1crbmp8O$lB" role="2Oq$k0">
                              <node concept="37vLTw" id="3GM_nagTAmr" role="1y58nS">
                                <ref role="3cqZAo" node="vM_ZBYYyUF" resolve="i" />
                              </node>
                              <node concept="37vLTw" id="3GM_nagTxpn" role="1y566C">
                                <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                              </node>
                            </node>
                            <node concept="liA8E" id="1crbmp8O$lE" role="2OqNvi">
                              <ref role="37wK5l" to="wyt6:~String.contains(java.lang.CharSequence)" resolve="contains" />
                              <node concept="Xl_RD" id="1crbmp8O$lF" role="37wK5m">
                                <property role="Xl_RC" value="merge=mps" />
                              </node>
                            </node>
                          </node>
                          <node concept="9aQIb" id="1crbmp8O$lG" role="9aQIa">
                            <node concept="3clFbS" id="1crbmp8O$lH" role="9aQI4">
                              <node concept="3clFbF" id="vM_ZBYYyUb" role="3cqZAp">
                                <node concept="37vLTI" id="vM_ZBYYyUc" role="3clFbG">
                                  <node concept="3cpWs3" id="vM_ZBYYyUd" role="37vLTx">
                                    <node concept="Xl_RD" id="vM_ZBYYyUe" role="3uHU7w">
                                      <property role="Xl_RC" value=" merge=mps" />
                                    </node>
                                    <node concept="1y4W85" id="vM_ZBYYyUf" role="3uHU7B">
                                      <node concept="37vLTw" id="3GM_nagTr3Y" role="1y58nS">
                                        <ref role="3cqZAo" node="vM_ZBYYyUF" resolve="i" />
                                      </node>
                                      <node concept="37vLTw" id="3GM_nagTta7" role="1y566C">
                                        <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="1y4W85" id="vM_ZBYYyUi" role="37vLTJ">
                                    <node concept="37vLTw" id="3GM_nagTtRV" role="1y58nS">
                                      <ref role="3cqZAo" node="vM_ZBYYyUF" resolve="i" />
                                    </node>
                                    <node concept="37vLTw" id="3GM_nagTvKt" role="1y566C">
                                      <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="3clFbF" id="vM_ZBYYyUl" role="3cqZAp">
                          <node concept="37vLTI" id="vM_ZBYYyUm" role="3clFbG">
                            <node concept="3clFbT" id="vM_ZBYYyUn" role="37vLTx" />
                            <node concept="37vLTw" id="3GM_nagTyKZ" role="37vLTJ">
                              <ref role="3cqZAo" node="vM_ZBYYyU4" resolve="addNew" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="2OqwBi" id="vM_ZBYYyUx" role="3clFbw">
                        <node concept="1y4W85" id="vM_ZBYYyUy" role="2Oq$k0">
                          <node concept="37vLTw" id="3GM_nagTr2F" role="1y58nS">
                            <ref role="3cqZAo" node="vM_ZBYYyUF" resolve="i" />
                          </node>
                          <node concept="37vLTw" id="3GM_nagT_yj" role="1y566C">
                            <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                          </node>
                        </node>
                        <node concept="liA8E" id="vM_ZBYYyU_" role="2OqNvi">
                          <ref role="37wK5l" to="wyt6:~String.matches(java.lang.String)" resolve="matches" />
                          <node concept="3cpWs3" id="vM_ZBYYyUA" role="37wK5m">
                            <node concept="3cpWs3" id="vM_ZBYYyUB" role="3uHU7B">
                              <node concept="2OqwBi" id="7HgN48qeJpG" role="3uHU7w">
                                <node concept="2GrUjf" id="nN$kLwgVbn" role="2Oq$k0">
                                  <ref role="2Gs0qQ" node="nN$kLwgVbj" resolve="ext" />
                                </node>
                                <node concept="liA8E" id="7HgN48qf461" role="2OqNvi">
                                  <ref role="37wK5l" to="4gyo:2TzypFyLPVl" resolve="getSuffix" />
                                </node>
                              </node>
                              <node concept="Xl_RD" id="vM_ZBYYyUD" role="3uHU7B">
                                <property role="Xl_RC" value="\\s*\\*\\." />
                              </node>
                            </node>
                            <node concept="Xl_RD" id="vM_ZBYYyUE" role="3uHU7w">
                              <property role="Xl_RC" value="\\s.*" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3cpWsn" id="vM_ZBYYyUF" role="1Duv9x">
                    <property role="TrG5h" value="i" />
                    <node concept="10Oyi0" id="vM_ZBYYyUG" role="1tU5fm" />
                    <node concept="3cmrfG" id="vM_ZBYYyUH" role="33vP2m">
                      <property role="3cmrfH" value="0" />
                    </node>
                  </node>
                  <node concept="3eOVzh" id="vM_ZBYYyUI" role="1Dwp0S">
                    <node concept="2OqwBi" id="vM_ZBYYyUJ" role="3uHU7w">
                      <node concept="37vLTw" id="3GM_nagTy1P" role="2Oq$k0">
                        <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                      </node>
                      <node concept="34oBXx" id="vM_ZBYYyUL" role="2OqNvi" />
                    </node>
                    <node concept="37vLTw" id="3GM_nagT$sU" role="3uHU7B">
                      <ref role="3cqZAo" node="vM_ZBYYyUF" resolve="i" />
                    </node>
                  </node>
                  <node concept="3uNrnE" id="vM_ZBYYyUN" role="1Dwrff">
                    <node concept="37vLTw" id="3GM_nagTyTI" role="2$L3a6">
                      <ref role="3cqZAo" node="vM_ZBYYyUF" resolve="i" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbJ" id="vM_ZBYYyUP" role="3cqZAp">
                  <node concept="3clFbS" id="vM_ZBYYyUQ" role="3clFbx">
                    <node concept="3clFbF" id="vM_ZBYYyUR" role="3cqZAp">
                      <node concept="2OqwBi" id="vM_ZBYYyUS" role="3clFbG">
                        <node concept="37vLTw" id="3GM_nagTBHn" role="2Oq$k0">
                          <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                        </node>
                        <node concept="TSZUe" id="vM_ZBYYyUU" role="2OqNvi">
                          <node concept="3cpWs3" id="vM_ZBYYyUV" role="25WWJ7">
                            <node concept="Xl_RD" id="vM_ZBYYyUW" role="3uHU7w">
                              <property role="Xl_RC" value=" text merge=mps" />
                            </node>
                            <node concept="3cpWs3" id="7zbsrrwTu9W" role="3uHU7B">
                              <node concept="Xl_RD" id="7zbsrrwTGbL" role="3uHU7B">
                                <property role="Xl_RC" value="*." />
                              </node>
                              <node concept="2OqwBi" id="7HgN48qfhOM" role="3uHU7w">
                                <node concept="2GrUjf" id="nN$kLwgVbo" role="2Oq$k0">
                                  <ref role="2Gs0qQ" node="nN$kLwgVbj" resolve="ext" />
                                </node>
                                <node concept="liA8E" id="7HgN48qftzr" role="2OqNvi">
                                  <ref role="37wK5l" to="4gyo:2TzypFyLPVl" resolve="getSuffix" />
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="37vLTw" id="3GM_nagTB4m" role="3clFbw">
                    <ref role="3cqZAo" node="vM_ZBYYyU4" resolve="addNew" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbH" id="7KtrAYnM__M" role="3cqZAp" />
            <node concept="3clFbJ" id="7KtrAYnMA4D" role="3cqZAp">
              <node concept="3clFbS" id="7KtrAYnMA4E" role="3clFbx">
                <node concept="3cpWs6" id="7KtrAYnMA4I" role="3cqZAp">
                  <node concept="Rm8GO" id="7KtrAYnMUX$" role="3cqZAk">
                    <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  </node>
                </node>
              </node>
              <node concept="37vLTw" id="2BHiRxgm9xg" role="3clFbw">
                <ref role="3cqZAo" node="vM_ZBYYySh" resolve="dryRun" />
              </node>
            </node>
            <node concept="3clFbH" id="7KtrAYnMVb7" role="3cqZAp" />
            <node concept="3clFbF" id="nN$kLwgW4z" role="3cqZAp">
              <node concept="2YIFZM" id="nN$kLwgW4_" role="3clFbG">
                <ref role="37wK5l" to="unno:4Lyu3ZyPndD" resolve="writeLines" />
                <ref role="1Pybhc" to="unno:4Lyu3ZyPncf" resolve="StringsIO" />
                <node concept="2OqwBi" id="nN$kLwgW4B" role="37wK5m">
                  <node concept="37vLTw" id="3GM_nagT$QW" role="2Oq$k0">
                    <ref role="3cqZAo" node="vM_ZBYYySn" resolve="attributesFile" />
                  </node>
                  <node concept="liA8E" id="nN$kLwgW4F" role="2OqNvi">
                    <ref role="37wK5l" to="jlff:~VirtualFile.getOutputStream(java.lang.Object)" resolve="getOutputStream" />
                    <node concept="3VsKOn" id="4QyrS$XomlE" role="37wK5m">
                      <ref role="3VsUkX" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
                    </node>
                  </node>
                </node>
                <node concept="37vLTw" id="3GM_nagTtXk" role="37wK5m">
                  <ref role="3cqZAo" node="nN$kLwgVaR" resolve="lines" />
                </node>
              </node>
            </node>
            <node concept="3cpWs6" id="1crbmp8O$m2" role="3cqZAp">
              <node concept="Rm8GO" id="1crbmp8O$m5" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="nN$kLwgV7E" role="1zxBo5">
            <node concept="XOnhg" id="nN$kLwgV7F" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="xvs04dIfM6" role="1tU5fm">
                <node concept="3uibUv" id="nN$kLwgV7I" role="nSUat">
                  <ref role="3uigEE" to="guwi:~IOException" resolve="IOException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="nN$kLwgV7H" role="1zc67A">
              <node concept="3cpWs6" id="1crbmp8O$m6" role="3cqZAp">
                <node concept="Rm8GO" id="1crbmp8O$m9" role="3cqZAk">
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="1crbmp8OhB6" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="vM_ZBYYzCM">
    <property role="TrG5h" value="GitMergeDriverInstaller" />
    <property role="3GE5qa" value="installers" />
    <node concept="3uibUv" id="1crbmp8Ohxn" role="1zkMxy">
      <ref role="3uigEE" node="1crbmp8Of6i" resolve="AbstractInstaller" />
    </node>
    <node concept="Wx3nA" id="1v1P0T11TOW" role="jymVt">
      <property role="TrG5h" value="MERGE_DRIVER" />
      <property role="3TUv4t" value="true" />
      <node concept="17QB3L" id="5NPYhdSjQC5" role="1tU5fm" />
      <node concept="3Tm6S6" id="5NPYhdSjONZ" role="1B3o_S" />
      <node concept="Xl_RD" id="5NPYhdSjVZX" role="33vP2m">
        <property role="Xl_RC" value="merge.mps.driver" />
      </node>
    </node>
    <node concept="Wx3nA" id="1v1P0T11VcO" role="jymVt">
      <property role="TrG5h" value="MERGE_DRIVER_NAME" />
      <property role="3TUv4t" value="true" />
      <node concept="17QB3L" id="5NPYhdSjWo5" role="1tU5fm" />
      <node concept="3Tm6S6" id="5NPYhdSjWo4" role="1B3o_S" />
      <node concept="Xl_RD" id="5NPYhdSjWo6" role="33vP2m">
        <property role="Xl_RC" value="merge.mps.name" />
      </node>
    </node>
    <node concept="2tJIrI" id="1v1P0T128jB" role="jymVt" />
    <node concept="Wx3nA" id="1v1P0T125EE" role="jymVt">
      <property role="TrG5h" value="MERGE_DRIVER_TITLE" />
      <property role="3TUv4t" value="true" />
      <node concept="17QB3L" id="1v1P0T11X$_" role="1tU5fm" />
      <node concept="3Tm6S6" id="1v1P0T11X$A" role="1B3o_S" />
      <node concept="Xl_RD" id="1v1P0T11X$B" role="33vP2m">
        <property role="Xl_RC" value="MPS merge driver" />
      </node>
    </node>
    <node concept="312cEg" id="4C1Obq30e1$" role="jymVt">
      <property role="TrG5h" value="myScriptFile" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="4C1Obq30e1_" role="1B3o_S" />
      <node concept="3uibUv" id="4C1Obq30e1C" role="1tU5fm">
        <ref role="3uigEE" to="guwi:~File" resolve="File" />
      </node>
      <node concept="2ShNRf" id="7Qh4dIZtaZ0" role="33vP2m">
        <node concept="1pGfFk" id="7Qh4dIZtaZ1" role="2ShVmc">
          <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.lang.String,java.lang.String)" resolve="File" />
          <node concept="2YIFZM" id="7Qh4dIZtaZ4" role="37wK5m">
            <ref role="37wK5l" to="bd8o:~PathManager.getConfigPath()" resolve="getConfigPath" />
            <ref role="1Pybhc" to="bd8o:~PathManager" resolve="PathManager" />
          </node>
          <node concept="Xl_RD" id="7Qh4dIZtaZ6" role="37wK5m">
            <property role="Xl_RC" value="mps-merger.sh" />
          </node>
        </node>
      </node>
    </node>
    <node concept="312cEg" id="7Qh4dIZrvBb" role="jymVt">
      <property role="TrG5h" value="mpsMergeDriver" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="7Qh4dIZrvBc" role="1B3o_S" />
      <node concept="17QB3L" id="7Qh4dIZrvBe" role="1tU5fm" />
    </node>
    <node concept="2tJIrI" id="7Qh4dIZru_4" role="jymVt" />
    <node concept="3clFbW" id="vM_ZBYYzCO" role="jymVt">
      <node concept="37vLTG" id="1crbmp8Of3R" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="1crbmp8Of3T" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="3cqZAl" id="vM_ZBYYzCP" role="3clF45" />
      <node concept="3Tm1VV" id="1crbmp8Of40" role="1B3o_S" />
      <node concept="3clFbS" id="vM_ZBYYzCR" role="3clF47">
        <node concept="XkiVB" id="1crbmp8Ohxp" role="3cqZAp">
          <ref role="37wK5l" node="1crbmp8Of6J" resolve="AbstractInstaller" />
          <node concept="37vLTw" id="2BHiRxgheG2" role="37wK5m">
            <ref role="3cqZAo" node="1crbmp8Of3R" resolve="project" />
          </node>
        </node>
        <node concept="3cpWs8" id="7Qh4dIZt5iQ" role="3cqZAp">
          <node concept="3cpWsn" id="7Qh4dIZt5iT" role="3cpWs9">
            <property role="TrG5h" value="scriptPath" />
            <node concept="17QB3L" id="7Qh4dIZt5iO" role="1tU5fm" />
            <node concept="2OqwBi" id="7Qh4dIZt6aK" role="33vP2m">
              <node concept="37vLTw" id="7Qh4dIZt6aL" role="2Oq$k0">
                <ref role="3cqZAo" node="4C1Obq30e1$" resolve="myScriptFile" />
              </node>
              <node concept="liA8E" id="7Qh4dIZt6aM" role="2OqNvi">
                <ref role="37wK5l" to="guwi:~File.getAbsolutePath()" resolve="getAbsolutePath" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="7Qh4dIZrwIA" role="3cqZAp">
          <node concept="3clFbS" id="7Qh4dIZrwIB" role="3clFbx">
            <node concept="3clFbF" id="7Qh4dIZrwIC" role="3cqZAp">
              <node concept="37vLTI" id="7Qh4dIZrwID" role="3clFbG">
                <node concept="2YIFZM" id="7Qh4dIZrwIE" role="37vLTx">
                  <ref role="1Pybhc" node="SsZOqrQPff" resolve="CommandLineGenerator" />
                  <ref role="37wK5l" node="4vuhNJsCPR" resolve="adaptPathForMsysGit" />
                  <node concept="37vLTw" id="7Qh4dIZrDi9" role="37wK5m">
                    <ref role="3cqZAo" node="7Qh4dIZt5iT" resolve="scriptPath" />
                  </node>
                </node>
                <node concept="37vLTw" id="7Qh4dIZrD2g" role="37vLTJ">
                  <ref role="3cqZAo" node="7Qh4dIZt5iT" resolve="scriptPath" />
                </node>
              </node>
            </node>
          </node>
          <node concept="10M0yZ" id="7Qh4dIZrwIH" role="3clFbw">
            <ref role="1PxDUh" to="zn9m:~SystemInfo" resolve="SystemInfo" />
            <ref role="3cqZAo" to="zn9m:~SystemInfo.isWindows" resolve="isWindows" />
          </node>
        </node>
        <node concept="3clFbF" id="7Qh4dIZrEzL" role="3cqZAp">
          <node concept="37vLTI" id="7Qh4dIZrFkA" role="3clFbG">
            <node concept="37vLTw" id="7Qh4dIZrEzJ" role="37vLTJ">
              <ref role="3cqZAo" node="7Qh4dIZrvBb" resolve="mpsMergeDriver" />
            </node>
            <node concept="2YIFZM" id="7Qh4dIZrFCd" role="37vLTx">
              <ref role="37wK5l" to="wyt6:~String.format(java.lang.String,java.lang.Object...)" resolve="format" />
              <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
              <node concept="Xl_RD" id="7Qh4dIZrFCe" role="37wK5m">
                <property role="Xl_RC" value="\&quot;%s\&quot; %%O %%A %%B %%L %%P" />
              </node>
              <node concept="37vLTw" id="7Qh4dIZrFCf" role="37wK5m">
                <ref role="3cqZAo" node="7Qh4dIZt5iT" resolve="scriptPath" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="1v1P0T12IMz" role="jymVt" />
    <node concept="3clFb_" id="1crbmp8Of4y" role="jymVt">
      <property role="TrG5h" value="install" />
      <node concept="37vLTG" id="1crbmp8Of7q" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="1crbmp8Ohxr" role="1tU5fm" />
      </node>
      <node concept="3uibUv" id="1crbmp8OhzW" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3clFbS" id="1crbmp8Of4$" role="3clF47">
        <node concept="3clFbJ" id="6v$pYWLqGHT" role="3cqZAp">
          <node concept="3clFbS" id="6v$pYWLqGHU" role="3clFbx">
            <node concept="3cpWs6" id="6v$pYWLqGHV" role="3cqZAp">
              <node concept="Rm8GO" id="SERxxViM0B" role="3cqZAk">
                <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3fqX7Q" id="6v$pYWLqGHX" role="3clFbw">
            <node concept="2YIFZM" id="6v$pYWLqGHY" role="3fr31v">
              <ref role="37wK5l" to="4rb9:60S3DtlPd$R" resolve="isGitPluginEnabled" />
              <ref role="1Pybhc" to="4rb9:60S3DtlPd$o" resolve="PluginUtil" />
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="5NPYhdSk02F" role="3cqZAp" />
        <node concept="3cpWs8" id="7Qh4dIZreA1" role="3cqZAp">
          <node concept="3cpWsn" id="7Qh4dIZreA2" role="3cpWs9">
            <property role="TrG5h" value="gitRoots" />
            <node concept="_YKpA" id="7Qh4dIZs8qZ" role="1tU5fm">
              <node concept="3uibUv" id="7Qh4dIZs8r1" role="_ZDj9">
                <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
              </node>
            </node>
            <node concept="1rXfSq" id="7Qh4dIZtgoX" role="33vP2m">
              <ref role="37wK5l" node="7Qh4dIZtgoT" resolve="getGitRoots" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="686lcMJyRz1" role="3cqZAp">
          <node concept="1PaTwC" id="686lcMJyRz2" role="1aUNEU">
            <node concept="3oM_SD" id="1v1P0T12ICE" role="1PaTwD">
              <property role="3oM_SC" value="check" />
            </node>
            <node concept="3oM_SD" id="686lcMJySNw" role="1PaTwD">
              <property role="3oM_SC" value="if" />
            </node>
            <node concept="3oM_SD" id="686lcMJySN$" role="1PaTwD">
              <property role="3oM_SC" value="we" />
            </node>
            <node concept="3oM_SD" id="686lcMJySSX" role="1PaTwD">
              <property role="3oM_SC" value="need" />
            </node>
            <node concept="3oM_SD" id="686lcMJyST3" role="1PaTwD">
              <property role="3oM_SC" value="something" />
            </node>
            <node concept="3oM_SD" id="686lcMJyT1c" role="1PaTwD">
              <property role="3oM_SC" value="to" />
            </node>
            <node concept="3oM_SD" id="686lcMJyT1k" role="1PaTwD">
              <property role="3oM_SC" value="install" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="686lcMJx7Nd" role="3cqZAp">
          <node concept="3cpWsn" id="686lcMJx7Ne" role="3cpWs9">
            <property role="TrG5h" value="states" />
            <node concept="_YKpA" id="686lcMJx78t" role="1tU5fm">
              <node concept="3uibUv" id="686lcMJx78w" role="_ZDj9">
                <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
            <node concept="1rXfSq" id="686lcMJx7Nf" role="33vP2m">
              <ref role="37wK5l" node="686lcMJwXy$" resolve="getAllStates" />
              <node concept="37vLTw" id="686lcMJztbd" role="37wK5m">
                <ref role="3cqZAo" node="7Qh4dIZreA2" resolve="gitRoots" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="686lcMJzfj5" role="3cqZAp" />
        <node concept="3clFbJ" id="686lcMJy8_6" role="3cqZAp">
          <node concept="3clFbS" id="686lcMJy8_8" role="3clFbx">
            <node concept="3clFbJ" id="686lcMJxbHk" role="3cqZAp">
              <node concept="3clFbS" id="686lcMJxbHl" role="3clFbx">
                <node concept="3cpWs6" id="686lcMJxbHm" role="3cqZAp">
                  <node concept="Rm8GO" id="686lcMJxbHn" role="3cqZAk">
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                  </node>
                </node>
              </node>
              <node concept="2OqwBi" id="686lcMJxbHo" role="3clFbw">
                <node concept="37vLTw" id="686lcMJxbHp" role="2Oq$k0">
                  <ref role="3cqZAo" node="686lcMJx7Ne" resolve="states" />
                </node>
                <node concept="2HxqBE" id="686lcMJxbHq" role="2OqNvi">
                  <node concept="1bVj0M" id="686lcMJxbHr" role="23t8la">
                    <node concept="3clFbS" id="686lcMJxbHs" role="1bW5cS">
                      <node concept="3clFbF" id="686lcMJxbHt" role="3cqZAp">
                        <node concept="3clFbC" id="686lcMJxbHu" role="3clFbG">
                          <node concept="Rm8GO" id="686lcMJxbHv" role="3uHU7w">
                            <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                            <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                          </node>
                          <node concept="37vLTw" id="686lcMJxbHw" role="3uHU7B">
                            <ref role="3cqZAo" node="5W7E4fV0XT8" resolve="s" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="gl6BB" id="5W7E4fV0XT8" role="1bW2Oz">
                      <property role="TrG5h" value="s" />
                      <node concept="2jxLKc" id="5W7E4fV0XT9" role="1tU5fm" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs6" id="686lcMJxbHz" role="3cqZAp">
              <node concept="3K4zz7" id="686lcMJxbH$" role="3cqZAk">
                <node concept="2OqwBi" id="686lcMJxbH_" role="3K4Cdx">
                  <node concept="37vLTw" id="686lcMJxbHA" role="2Oq$k0">
                    <ref role="3cqZAo" node="686lcMJx7Ne" resolve="states" />
                  </node>
                  <node concept="2HwmR7" id="686lcMJxbHB" role="2OqNvi">
                    <node concept="1bVj0M" id="686lcMJxbHC" role="23t8la">
                      <node concept="3clFbS" id="686lcMJxbHD" role="1bW5cS">
                        <node concept="3clFbF" id="686lcMJxbHE" role="3cqZAp">
                          <node concept="3clFbC" id="686lcMJxbHF" role="3clFbG">
                            <node concept="37vLTw" id="686lcMJxbHG" role="3uHU7B">
                              <ref role="3cqZAo" node="5W7E4fV0XTa" resolve="s" />
                            </node>
                            <node concept="Rm8GO" id="686lcMJxbHH" role="3uHU7w">
                              <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                              <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="gl6BB" id="5W7E4fV0XTa" role="1bW2Oz">
                        <property role="TrG5h" value="s" />
                        <node concept="2jxLKc" id="5W7E4fV0XTb" role="1tU5fm" />
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="Rm8GO" id="686lcMJxbHK" role="3K4GZi">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                </node>
                <node concept="Rm8GO" id="686lcMJxbHL" role="3K4E3e">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                </node>
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="686lcMJy9uq" role="3clFbw">
            <ref role="3cqZAo" node="1crbmp8Of7q" resolve="dryRun" />
          </node>
        </node>
        <node concept="3clFbH" id="5NwFio4OVB0" role="3cqZAp" />
        <node concept="3SKdUt" id="491E0fxvZiJ" role="3cqZAp">
          <node concept="1PaTwC" id="491E0fxvZiK" role="1aUNEU">
            <node concept="3oM_SD" id="491E0fxvZiL" role="1PaTwD">
              <property role="3oM_SC" value="copy" />
            </node>
            <node concept="3oM_SD" id="491E0fxvZiM" role="1PaTwD">
              <property role="3oM_SC" value="driver" />
            </node>
            <node concept="3oM_SD" id="491E0fxvZiN" role="1PaTwD">
              <property role="3oM_SC" value="files" />
            </node>
            <node concept="3oM_SD" id="491E0fxvZiO" role="1PaTwD">
              <property role="3oM_SC" value="to" />
            </node>
            <node concept="3oM_SD" id="491E0fxvZiP" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="491E0fxvZiQ" role="1PaTwD">
              <property role="3oM_SC" value="proper" />
            </node>
            <node concept="3oM_SD" id="491E0fxw4GD" role="1PaTwD">
              <property role="3oM_SC" value="place" />
            </node>
            <node concept="3oM_SD" id="5NwFio4OWHd" role="1PaTwD">
              <property role="3oM_SC" value="(only" />
            </node>
            <node concept="3oM_SD" id="5NwFio4OYny" role="1PaTwD">
              <property role="3oM_SC" value="once)" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="491E0fxvZiS" role="3cqZAp">
          <node concept="2OqwBi" id="491E0fxvZiT" role="3clFbG">
            <node concept="2YIFZM" id="491E0fxvZiU" role="2Oq$k0">
              <ref role="1Pybhc" node="fZ9ka7YMG8" resolve="MergeDriverPacker" />
              <ref role="37wK5l" node="7cEItjJEuSx" resolve="getInstance" />
            </node>
            <node concept="liA8E" id="491E0fxvZiV" role="2OqNvi">
              <ref role="37wK5l" node="7cEItjJE$21" resolve="pack" />
              <node concept="37vLTw" id="491E0fxvZiW" role="37wK5m">
                <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="686lcMJyKBt" role="3cqZAp">
          <node concept="1PaTwC" id="686lcMJyKBu" role="1aUNEU">
            <node concept="3oM_SD" id="686lcMJyLr6" role="1PaTwD">
              <property role="3oM_SC" value="install" />
            </node>
            <node concept="3oM_SD" id="686lcMJyLr8" role="1PaTwD">
              <property role="3oM_SC" value="settings" />
            </node>
            <node concept="3oM_SD" id="5NwFio4P0JM" role="1PaTwD">
              <property role="3oM_SC" value="for" />
            </node>
            <node concept="3oM_SD" id="5NwFio4P0JT" role="1PaTwD">
              <property role="3oM_SC" value="each" />
            </node>
            <node concept="3oM_SD" id="5NwFio4P4dT" role="1PaTwD">
              <property role="3oM_SC" value="repository" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="686lcMJzKe5" role="3cqZAp">
          <node concept="3cpWsn" id="686lcMJzKe8" role="3cpWs9">
            <property role="TrG5h" value="failed" />
            <node concept="10Oyi0" id="686lcMJzKe3" role="1tU5fm" />
            <node concept="3cmrfG" id="686lcMJzU54" role="33vP2m">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="686lcMJzMO2" role="3cqZAp">
          <node concept="3cpWsn" id="686lcMJzMO5" role="3cpWs9">
            <property role="TrG5h" value="installed" />
            <node concept="10Oyi0" id="686lcMJzMO0" role="1tU5fm" />
            <node concept="3cmrfG" id="686lcMJzTQi" role="33vP2m">
              <property role="3cmrfH" value="0" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="686lcMJzPcQ" role="3cqZAp">
          <node concept="3cpWsn" id="686lcMJzPcT" role="3cpWs9">
            <property role="TrG5h" value="failedRoots" />
            <node concept="17QB3L" id="686lcMJzPcO" role="1tU5fm" />
            <node concept="Xl_RD" id="686lcMJzQZs" role="33vP2m">
              <property role="Xl_RC" value="" />
            </node>
          </node>
        </node>
        <node concept="1_o_46" id="686lcMJz$4m" role="3cqZAp">
          <node concept="1_o_bx" id="686lcMJz$4o" role="1_o_by">
            <node concept="1_o_bG" id="686lcMJz$4q" role="1_o_aQ">
              <property role="TrG5h" value="root" />
            </node>
            <node concept="37vLTw" id="686lcMJzA8v" role="1_o_bz">
              <ref role="3cqZAo" node="7Qh4dIZreA2" resolve="gitRoots" />
            </node>
          </node>
          <node concept="1_o_bx" id="686lcMJz_oL" role="1_o_by">
            <node concept="1_o_bG" id="686lcMJz_oM" role="1_o_aQ">
              <property role="TrG5h" value="s" />
            </node>
            <node concept="37vLTw" id="686lcMJz_Pk" role="1_o_bz">
              <ref role="3cqZAo" node="686lcMJx7Ne" resolve="states" />
            </node>
          </node>
          <node concept="3clFbS" id="686lcMJz$4u" role="2LFqv$">
            <node concept="3clFbJ" id="686lcMJzAiO" role="3cqZAp">
              <node concept="3clFbC" id="686lcMJzAUU" role="3clFbw">
                <node concept="3M$PaV" id="686lcMJzArT" role="3uHU7B">
                  <ref role="3M$S_o" node="686lcMJz_oM" resolve="s" />
                </node>
                <node concept="Rm8GO" id="686lcMJzDUE" role="3uHU7w">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                </node>
              </node>
              <node concept="3clFbS" id="686lcMJzAiQ" role="3clFbx">
                <node concept="3N13vt" id="686lcMJzEd6" role="3cqZAp" />
              </node>
            </node>
            <node concept="3clFbJ" id="686lcMJzEqj" role="3cqZAp">
              <node concept="3clFbS" id="686lcMJzEql" role="3clFbx">
                <node concept="3clFbF" id="686lcMJzR8S" role="3cqZAp">
                  <node concept="3uNrnE" id="686lcMJzRH3" role="3clFbG">
                    <node concept="37vLTw" id="686lcMJzRH5" role="2$L3a6">
                      <ref role="3cqZAo" node="686lcMJzMO5" resolve="installed" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3clFbC" id="686lcMJzI7_" role="3clFbw">
                <node concept="1rXfSq" id="686lcMJzH7T" role="3uHU7B">
                  <ref role="37wK5l" node="7Qh4dIZrLqP" resolve="installForRoot" />
                  <node concept="3M$PaV" id="686lcMJzHxm" role="37wK5m">
                    <ref role="3M$S_o" node="686lcMJz$4q" resolve="root" />
                  </node>
                  <node concept="3clFbT" id="1v1P0T12syM" role="37wK5m" />
                </node>
                <node concept="Rm8GO" id="686lcMJzInE" role="3uHU7w">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                </node>
              </node>
              <node concept="9aQIb" id="686lcMJzSbk" role="9aQIa">
                <node concept="3clFbS" id="686lcMJzSbl" role="9aQI4">
                  <node concept="3clFbF" id="686lcMJzUZe" role="3cqZAp">
                    <node concept="d57v9" id="686lcMJzVhS" role="3clFbG">
                      <node concept="3cpWs3" id="686lcMJ$6Go" role="37vLTx">
                        <node concept="2OqwBi" id="686lcMJzVAP" role="3uHU7w">
                          <node concept="3M$PaV" id="686lcMJzVrm" role="2Oq$k0">
                            <ref role="3M$S_o" node="686lcMJz$4q" resolve="root" />
                          </node>
                          <node concept="liA8E" id="686lcMJzX3$" role="2OqNvi">
                            <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                          </node>
                        </node>
                        <node concept="Xl_RD" id="6PTc1gp6TGv" role="3uHU7B">
                          <property role="Xl_RC" value="\n" />
                        </node>
                      </node>
                      <node concept="37vLTw" id="686lcMJzUZc" role="37vLTJ">
                        <ref role="3cqZAo" node="686lcMJzPcT" resolve="failedRoots" />
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbF" id="686lcMJzUeR" role="3cqZAp">
                    <node concept="3uNrnE" id="686lcMJzUDI" role="3clFbG">
                      <node concept="37vLTw" id="686lcMJzUDK" role="2$L3a6">
                        <ref role="3cqZAo" node="686lcMJzKe8" resolve="failed" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="686lcMJ$gJj" role="3cqZAp">
          <node concept="1PaTwC" id="686lcMJ$gJk" role="1aUNEU">
            <node concept="3oM_SD" id="686lcMJ$gJl" role="1PaTwD">
              <property role="3oM_SC" value="show" />
            </node>
            <node concept="3oM_SD" id="686lcMJ$gJm" role="1PaTwD">
              <property role="3oM_SC" value="message" />
            </node>
            <node concept="3oM_SD" id="686lcMJ$gJn" role="1PaTwD">
              <property role="3oM_SC" value="about" />
            </node>
            <node concept="3oM_SD" id="686lcMJ$gJo" role="1PaTwD">
              <property role="3oM_SC" value="results" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="686lcMJ$mOs" role="3cqZAp">
          <node concept="3cpWsn" id="686lcMJ$mOv" role="3cpWs9">
            <property role="TrG5h" value="resultMessage" />
            <node concept="17QB3L" id="686lcMJ$mOq" role="1tU5fm" />
            <node concept="3cpWs3" id="686lcMJ$pJI" role="33vP2m">
              <node concept="Xl_RD" id="686lcMJ$pOx" role="3uHU7w">
                <property role="Xl_RC" value=" updated." />
              </node>
              <node concept="3cpWs3" id="491E0fxw8oy" role="3uHU7B">
                <node concept="Xl_RD" id="491E0fxw8oC" role="3uHU7B">
                  <property role="Xl_RC" value="merge driver" />
                </node>
                <node concept="1eOMI4" id="491E0fxw8Ee" role="3uHU7w">
                  <node concept="3K4zz7" id="491E0fxwhFe" role="1eOMHV">
                    <node concept="Xl_RD" id="491E0fxwiiL" role="3K4GZi" />
                    <node concept="3eOSWO" id="491E0fxwgW3" role="3K4Cdx">
                      <node concept="3cmrfG" id="491E0fxwh0Q" role="3uHU7w">
                        <property role="3cmrfH" value="0" />
                      </node>
                      <node concept="37vLTw" id="491E0fxwg5B" role="3uHU7B">
                        <ref role="3cqZAo" node="686lcMJzMO5" resolve="installed" />
                      </node>
                    </node>
                    <node concept="3cpWs3" id="686lcMJ$qjI" role="3K4E3e">
                      <node concept="Xl_RD" id="491E0fxw8oE" role="3uHU7B">
                        <property role="Xl_RC" value=" and settings for " />
                      </node>
                      <node concept="2YIFZM" id="686lcMJ$oZf" role="3uHU7w">
                        <ref role="37wK5l" to="18ew:~NameUtil.formatNumericalString(int,java.lang.String)" resolve="formatNumericalString" />
                        <ref role="1Pybhc" to="18ew:~NameUtil" resolve="NameUtil" />
                        <node concept="37vLTw" id="686lcMJ$pk3" role="37wK5m">
                          <ref role="3cqZAo" node="686lcMJzMO5" resolve="installed" />
                        </node>
                        <node concept="Xl_RD" id="686lcMJ$oZj" role="37wK5m">
                          <property role="Xl_RC" value="repository" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="686lcMJ$sWt" role="3cqZAp">
          <node concept="3clFbS" id="686lcMJ$sWv" role="3clFbx">
            <node concept="3clFbF" id="686lcMJ$v6J" role="3cqZAp">
              <node concept="d57v9" id="686lcMJ$vpn" role="3clFbG">
                <node concept="37vLTw" id="686lcMJ$v6H" role="37vLTJ">
                  <ref role="3cqZAo" node="686lcMJ$mOv" resolve="resultMessage" />
                </node>
                <node concept="3cpWs3" id="6PTc1gp6fMI" role="37vLTx">
                  <node concept="37vLTw" id="6PTc1gp6gyD" role="3uHU7w">
                    <ref role="3cqZAo" node="686lcMJzPcT" resolve="failedRoots" />
                  </node>
                  <node concept="3cpWs3" id="686lcMJ$vDs" role="3uHU7B">
                    <node concept="3cpWs3" id="6PTc1gp6f62" role="3uHU7B">
                      <node concept="Xl_RD" id="6PTc1gp6fgz" role="3uHU7B">
                        <property role="Xl_RC" value="\n" />
                      </node>
                      <node concept="2YIFZM" id="686lcMJ$vu8" role="3uHU7w">
                        <ref role="1Pybhc" to="18ew:~NameUtil" resolve="NameUtil" />
                        <ref role="37wK5l" to="18ew:~NameUtil.formatNumericalString(int,java.lang.String)" resolve="formatNumericalString" />
                        <node concept="37vLTw" id="6PTc1gp6hFB" role="37wK5m">
                          <ref role="3cqZAo" node="686lcMJzKe8" resolve="failed" />
                        </node>
                        <node concept="Xl_RD" id="686lcMJ$vua" role="37wK5m">
                          <property role="Xl_RC" value="repository" />
                        </node>
                      </node>
                    </node>
                    <node concept="Xl_RD" id="686lcMJ$vIf" role="3uHU7w">
                      <property role="Xl_RC" value=" not updated:" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3eOSWO" id="686lcMJ$uFB" role="3clFbw">
            <node concept="3cmrfG" id="686lcMJ$uKq" role="3uHU7w">
              <property role="3cmrfH" value="0" />
            </node>
            <node concept="37vLTw" id="686lcMJ$tYC" role="3uHU7B">
              <ref role="3cqZAo" node="686lcMJzKe8" resolve="failed" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="686lcMJ$k1Y" role="3cqZAp">
          <node concept="2YIFZM" id="686lcMJ$k1Z" role="3clFbG">
            <ref role="1Pybhc" to="jkm4:~Messages" resolve="Messages" />
            <ref role="37wK5l" to="jkm4:~Messages.showInfoMessage(com.intellij.openapi.project.Project,java.lang.String,java.lang.String)" resolve="showInfoMessage" />
            <node concept="37vLTw" id="686lcMJ$k20" role="37wK5m">
              <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
            </node>
            <node concept="37vLTw" id="686lcMJ$y8B" role="37wK5m">
              <ref role="3cqZAo" node="686lcMJ$mOv" resolve="resultMessage" />
            </node>
            <node concept="Xl_RD" id="686lcMJ$k26" role="37wK5m">
              <property role="Xl_RC" value="Git Merge Driver Installer" />
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="686lcMJzz4q" role="3cqZAp" />
        <node concept="3cpWs6" id="686lcMJ$z_U" role="3cqZAp">
          <node concept="3K4zz7" id="686lcMJ$EkM" role="3cqZAk">
            <node concept="3clFbC" id="686lcMJ$BYK" role="3K4Cdx">
              <node concept="3cmrfG" id="686lcMJ$DEK" role="3uHU7w">
                <property role="3cmrfH" value="0" />
              </node>
              <node concept="37vLTw" id="686lcMJ$Abk" role="3uHU7B">
                <ref role="3cqZAo" node="686lcMJzKe8" resolve="failed" />
              </node>
            </node>
            <node concept="Rm8GO" id="686lcMJ$FfS" role="3K4E3e">
              <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
            </node>
            <node concept="Rm8GO" id="686lcMJ$GOl" role="3K4GZi">
              <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tmbuc" id="1crbmp8Of7p" role="1B3o_S" />
      <node concept="2AHcQZ" id="1crbmp8Oh$2" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
      <node concept="2AHcQZ" id="3tYsUK_U_19" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="2tJIrI" id="5NwFio4P9if" role="jymVt" />
    <node concept="3clFb_" id="7Qh4dIZtgoT" role="jymVt">
      <property role="TrG5h" value="getGitRoots" />
      <node concept="3Tm6S6" id="7Qh4dIZtgoU" role="1B3o_S" />
      <node concept="_YKpA" id="7Qh4dIZtgoV" role="3clF45">
        <node concept="3uibUv" id="7Qh4dIZtgoW" role="_ZDj9">
          <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
        </node>
      </node>
      <node concept="3clFbS" id="7Qh4dIZtgoj" role="3clF47">
        <node concept="3cpWs6" id="7Qh4dIZtgoN" role="3cqZAp">
          <node concept="2OqwBi" id="7Qh4dIZtgoq" role="3cqZAk">
            <node concept="2OqwBi" id="7Qh4dIZtgor" role="2Oq$k0">
              <node concept="2OqwBi" id="7Qh4dIZtgos" role="2Oq$k0">
                <node concept="2OqwBi" id="7Qh4dIZtgot" role="2Oq$k0">
                  <node concept="liA8E" id="7Qh4dIZtgoy" role="2OqNvi">
                    <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getAllVcsRoots()" resolve="getAllVcsRoots" />
                  </node>
                  <node concept="2YIFZM" id="1Ctxzt5vwc$" role="2Oq$k0">
                    <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getInstance(com.intellij.openapi.project.Project)" resolve="getInstance" />
                    <ref role="1Pybhc" to="jlcv:~ProjectLevelVcsManager" resolve="ProjectLevelVcsManager" />
                    <node concept="37vLTw" id="1Ctxzt5vxa5" role="37wK5m">
                      <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                    </node>
                  </node>
                </node>
                <node concept="39bAoz" id="7Qh4dIZtgoz" role="2OqNvi" />
              </node>
              <node concept="3zZkjj" id="7Qh4dIZtgo$" role="2OqNvi">
                <node concept="1bVj0M" id="7Qh4dIZtgo_" role="23t8la">
                  <node concept="3clFbS" id="7Qh4dIZtgoA" role="1bW5cS">
                    <node concept="3clFbF" id="7Qh4dIZtgoB" role="3cqZAp">
                      <node concept="2ZW3vV" id="1v1P0T12gGP" role="3clFbG">
                        <node concept="3uibUv" id="4wxeloVyHi1" role="2ZW6by">
                          <ref role="3uigEE" to="hr4p:~GitVcs" resolve="GitVcs" />
                        </node>
                        <node concept="2OqwBi" id="1v1P0T12e_3" role="2ZW6bz">
                          <node concept="37vLTw" id="1v1P0T12dAd" role="2Oq$k0">
                            <ref role="3cqZAo" node="5W7E4fV0XTc" resolve="it" />
                          </node>
                          <node concept="liA8E" id="1v1P0T12ft1" role="2OqNvi">
                            <ref role="37wK5l" to="jlcv:~VcsRoot.getVcs()" resolve="getVcs" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="gl6BB" id="5W7E4fV0XTc" role="1bW2Oz">
                    <property role="TrG5h" value="it" />
                    <node concept="2jxLKc" id="5W7E4fV0XTd" role="1tU5fm" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="ANE8D" id="7Qh4dIZtgoM" role="2OqNvi" />
          </node>
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="686lcMJwXy$" role="jymVt">
      <property role="TrG5h" value="getAllStates" />
      <node concept="3clFbS" id="686lcMJwXyB" role="3clF47">
        <node concept="3clFbF" id="686lcMJwZbF" role="3cqZAp">
          <node concept="2OqwBi" id="686lcMJx17n" role="3clFbG">
            <node concept="2OqwBi" id="686lcMJwZbI" role="2Oq$k0">
              <node concept="37vLTw" id="686lcMJzlQ4" role="2Oq$k0">
                <ref role="3cqZAo" node="686lcMJzgyC" resolve="roots" />
              </node>
              <node concept="3$u5V9" id="686lcMJwZbK" role="2OqNvi">
                <node concept="1bVj0M" id="686lcMJwZbL" role="23t8la">
                  <node concept="3clFbS" id="686lcMJwZbM" role="1bW5cS">
                    <node concept="3clFbF" id="686lcMJwZbN" role="3cqZAp">
                      <node concept="1rXfSq" id="686lcMJwZbO" role="3clFbG">
                        <ref role="37wK5l" node="7Qh4dIZrLqP" resolve="installForRoot" />
                        <node concept="37vLTw" id="686lcMJwZbP" role="37wK5m">
                          <ref role="3cqZAo" node="5W7E4fV0XTe" resolve="r" />
                        </node>
                        <node concept="3clFbT" id="686lcMJx1KC" role="37wK5m">
                          <property role="3clFbU" value="true" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="gl6BB" id="5W7E4fV0XTe" role="1bW2Oz">
                    <property role="TrG5h" value="r" />
                    <node concept="2jxLKc" id="5W7E4fV0XTf" role="1tU5fm" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="ANE8D" id="686lcMJx1$6" role="2OqNvi" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="686lcMJwW6s" role="1B3o_S" />
      <node concept="_YKpA" id="686lcMJwXe3" role="3clF45">
        <node concept="3uibUv" id="686lcMJwXpn" role="_ZDj9">
          <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
        </node>
      </node>
      <node concept="37vLTG" id="686lcMJzgyC" role="3clF46">
        <property role="TrG5h" value="roots" />
        <node concept="_YKpA" id="686lcMJzgyA" role="1tU5fm">
          <node concept="3uibUv" id="686lcMJziV9" role="_ZDj9">
            <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
          </node>
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="686lcMJznug" role="jymVt">
      <property role="TrG5h" value="getAllStates" />
      <node concept="3clFbS" id="686lcMJznuh" role="3clF47">
        <node concept="3clFbF" id="686lcMJznui" role="3cqZAp">
          <node concept="1rXfSq" id="686lcMJzr26" role="3clFbG">
            <ref role="37wK5l" node="686lcMJwXy$" resolve="getAllStates" />
            <node concept="1rXfSq" id="686lcMJzrza" role="37wK5m">
              <ref role="37wK5l" node="7Qh4dIZtgoT" resolve="getGitRoots" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="686lcMJznuw" role="1B3o_S" />
      <node concept="_YKpA" id="686lcMJznux" role="3clF45">
        <node concept="3uibUv" id="686lcMJznuy" role="_ZDj9">
          <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="7Qh4dIZsXpB" role="jymVt" />
    <node concept="3clFb_" id="7Qh4dIZrLqP" role="jymVt">
      <property role="TrG5h" value="installForRoot" />
      <node concept="37vLTG" id="7Qh4dIZrNMs" role="3clF46">
        <property role="TrG5h" value="vcsRoot" />
        <node concept="3uibUv" id="7Qh4dIZrQbc" role="1tU5fm">
          <ref role="3uigEE" to="jlcv:~VcsRoot" resolve="VcsRoot" />
        </node>
      </node>
      <node concept="37vLTG" id="7Qh4dIZrMvq" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="7Qh4dIZrNz_" role="1tU5fm" />
      </node>
      <node concept="3clFbS" id="7Qh4dIZrLqS" role="3clF47">
        <node concept="3J1_TO" id="7Qh4dIZrRZm" role="3cqZAp">
          <node concept="3clFbS" id="7Qh4dIZrRZn" role="1zxBo7">
            <node concept="3cpWs8" id="7Qh4dIZrRZo" role="3cqZAp">
              <node concept="3cpWsn" id="7Qh4dIZrRZp" role="3cpWs9">
                <property role="TrG5h" value="currentDriver" />
                <node concept="17QB3L" id="7Qh4dIZrRZq" role="1tU5fm" />
                <node concept="2YIFZM" id="7Qh4dIZrRZr" role="33vP2m">
                  <ref role="1Pybhc" node="5NwFio4S_lA" resolve="GitConfigUtilWrapped" />
                  <ref role="37wK5l" node="5NwFio4S_C3" resolve="getValue" />
                  <node concept="37vLTw" id="7Qh4dIZrRZs" role="37wK5m">
                    <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                  </node>
                  <node concept="2OqwBi" id="7Qh4dIZrTXy" role="37wK5m">
                    <node concept="37vLTw" id="7Qh4dIZrTH9" role="2Oq$k0">
                      <ref role="3cqZAo" node="7Qh4dIZrNMs" resolve="vcsRoot" />
                    </node>
                    <node concept="liA8E" id="7Qh4dIZrUab" role="2OqNvi">
                      <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                    </node>
                  </node>
                  <node concept="37vLTw" id="7Qh4dIZrRZw" role="37wK5m">
                    <ref role="3cqZAo" node="1v1P0T11TOW" resolve="MERGE_DRIVER" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="7Qh4dIZrRZx" role="3cqZAp">
              <node concept="3clFbS" id="7Qh4dIZrRZy" role="3clFbx">
                <node concept="3cpWs6" id="7Qh4dIZrRZz" role="3cqZAp">
                  <node concept="Rm8GO" id="7Qh4dIZrRZ$" role="3cqZAk">
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                  </node>
                </node>
              </node>
              <node concept="1Wc70l" id="7Qh4dIZrRZ_" role="3clFbw">
                <node concept="37vLTw" id="7Qh4dIZrRZA" role="3uHU7w">
                  <ref role="3cqZAo" node="7Qh4dIZrMvq" resolve="dryRun" />
                </node>
                <node concept="2OqwBi" id="7Qh4dIZrRZB" role="3uHU7B">
                  <node concept="37vLTw" id="7Qh4dIZrRZC" role="2Oq$k0">
                    <ref role="3cqZAo" node="7Qh4dIZrRZp" resolve="currentDriver" />
                  </node>
                  <node concept="17RlXB" id="7Qh4dIZrRZD" role="2OqNvi" />
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="7Qh4dIZrRZE" role="3cqZAp">
              <node concept="3clFbS" id="7Qh4dIZrRZF" role="3clFbx">
                <node concept="3cpWs6" id="7Qh4dIZrRZG" role="3cqZAp">
                  <node concept="Rm8GO" id="7Qh4dIZrRZH" role="3cqZAk">
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                  </node>
                </node>
              </node>
              <node concept="1Wc70l" id="7Qh4dIZrRZI" role="3clFbw">
                <node concept="37vLTw" id="7Qh4dIZrRZJ" role="3uHU7w">
                  <ref role="3cqZAo" node="7Qh4dIZrMvq" resolve="dryRun" />
                </node>
                <node concept="3fqX7Q" id="7Qh4dIZrRZK" role="3uHU7B">
                  <node concept="1eOMI4" id="7Qh4dIZrRZL" role="3fr31v">
                    <node concept="2OqwBi" id="7Qh4dIZrRZM" role="1eOMHV">
                      <node concept="37vLTw" id="7Qh4dIZrRZN" role="2Oq$k0">
                        <ref role="3cqZAo" node="7Qh4dIZrvBb" resolve="mpsMergeDriver" />
                      </node>
                      <node concept="liA8E" id="7Qh4dIZrRZO" role="2OqNvi">
                        <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                        <node concept="37vLTw" id="7Qh4dIZrRZP" role="37wK5m">
                          <ref role="3cqZAo" node="7Qh4dIZrRZp" resolve="currentDriver" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="7Qh4dIZrRZQ" role="1zxBo5">
            <node concept="XOnhg" id="7Qh4dIZrS06" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="xvs04dIfM8" role="1tU5fm">
                <node concept="3uibUv" id="7Qh4dIZrS07" role="nSUat">
                  <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="7Qh4dIZrRZR" role="1zc67A">
              <node concept="RRSsy" id="7Qh4dIZrRZS" role="3cqZAp">
                <property role="RRSoG" value="gZ5fksE/warn" />
                <node concept="Xl_RD" id="7Qh4dIZrRZT" role="RRSoy">
                  <property role="Xl_RC" value="Can't get value" />
                </node>
                <node concept="37vLTw" id="7Qh4dIZrRZU" role="RRSow">
                  <ref role="3cqZAo" node="7Qh4dIZrS06" resolve="e" />
                </node>
              </node>
              <node concept="3clFbJ" id="4JqTvMa_Ltc" role="3cqZAp">
                <node concept="3fqX7Q" id="4JqTvMa_Ltf" role="3clFbw">
                  <node concept="37vLTw" id="4JqTvMa_Lth" role="3fr31v">
                    <ref role="3cqZAo" node="7Qh4dIZrMvq" resolve="dryRun" />
                  </node>
                </node>
                <node concept="3clFbS" id="4JqTvMa_Lti" role="3clFbx">
                  <node concept="3clFbF" id="7Qh4dIZrRZV" role="3cqZAp">
                    <node concept="2YIFZM" id="7Qh4dIZrRZW" role="3clFbG">
                      <ref role="37wK5l" to="jkm4:~Messages.showErrorDialog(com.intellij.openapi.project.Project,java.lang.String,java.lang.String)" resolve="showErrorDialog" />
                      <ref role="1Pybhc" to="jkm4:~Messages" resolve="Messages" />
                      <node concept="37vLTw" id="7Qh4dIZrRZX" role="37wK5m">
                        <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                      </node>
                      <node concept="3cpWs3" id="7Qh4dIZrRZY" role="37wK5m">
                        <node concept="2OqwBi" id="7Qh4dIZrRZZ" role="3uHU7w">
                          <node concept="37vLTw" id="7Qh4dIZrS00" role="2Oq$k0">
                            <ref role="3cqZAo" node="7Qh4dIZrS06" resolve="e" />
                          </node>
                          <node concept="liA8E" id="7Qh4dIZrS01" role="2OqNvi">
                            <ref role="37wK5l" to="jlcw:~VcsException.getMessage()" resolve="getMessage" />
                          </node>
                        </node>
                        <node concept="Xl_RD" id="7Qh4dIZrS02" role="3uHU7B">
                          <property role="Xl_RC" value="Can't get current Git merge driver settings: " />
                        </node>
                      </node>
                      <node concept="Xl_RD" id="7Qh4dIZrS03" role="37wK5m">
                        <property role="Xl_RC" value="Git Merge Driver Settings" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="7Qh4dIZrS04" role="3cqZAp">
                <node concept="Rm8GO" id="7Qh4dIZrS05" role="3cqZAk">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="7Qh4dIZrS08" role="3cqZAp" />
        <node concept="3cpWs8" id="7Qh4dIZrS0s" role="3cqZAp">
          <node concept="3cpWsn" id="7Qh4dIZrS0t" role="3cpWs9">
            <property role="TrG5h" value="createScriptResult" />
            <node concept="3uibUv" id="7Qh4dIZrS0u" role="1tU5fm">
              <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
            </node>
            <node concept="2YIFZM" id="7Qh4dIZrS0v" role="33vP2m">
              <ref role="37wK5l" node="4C1Obq304LR" resolve="generateScript" />
              <ref role="1Pybhc" node="4C1Obq304LK" resolve="ScriptGenerator" />
              <node concept="37vLTw" id="7Qh4dIZrS0w" role="37wK5m">
                <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
              </node>
              <node concept="10M0yZ" id="7Qh4dIZrS0x" role="37wK5m">
                <ref role="1PxDUh" to="4gyo:2TzypFyLI5d" resolve="MergeDriverMain" />
                <ref role="3cqZAo" to="4gyo:7zbsrrw7PNf" resolve="NO_FILETYPE" />
              </node>
              <node concept="10M0yZ" id="7Qh4dIZrS0y" role="37wK5m">
                <ref role="1PxDUh" node="4C1Obq304LK" resolve="ScriptGenerator" />
                <ref role="3cqZAo" node="4C1Obq305j9" resolve="GIT" />
              </node>
              <node concept="37vLTw" id="7Qh4dIZrS0z" role="37wK5m">
                <ref role="3cqZAo" node="4C1Obq30e1$" resolve="myScriptFile" />
              </node>
              <node concept="37vLTw" id="7Qh4dIZrS0$" role="37wK5m">
                <ref role="3cqZAo" node="7Qh4dIZrMvq" resolve="dryRun" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="7Qh4dIZrS0D" role="3cqZAp">
          <node concept="3clFbS" id="7Qh4dIZrS0E" role="3clFbx">
            <node concept="3cpWs6" id="7Qh4dIZrS0F" role="3cqZAp">
              <node concept="37vLTw" id="7Qh4dIZrS0G" role="3cqZAk">
                <ref role="3cqZAo" node="7Qh4dIZrS0t" resolve="createScriptResult" />
              </node>
            </node>
          </node>
          <node concept="22lmx$" id="7Qh4dIZrS0H" role="3clFbw">
            <node concept="37vLTw" id="7Qh4dIZrS0I" role="3uHU7B">
              <ref role="3cqZAo" node="7Qh4dIZrMvq" resolve="dryRun" />
            </node>
            <node concept="3y3z36" id="7Qh4dIZrS0J" role="3uHU7w">
              <node concept="Rm8GO" id="7Qh4dIZrS0K" role="3uHU7w">
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
              </node>
              <node concept="37vLTw" id="7Qh4dIZrS0L" role="3uHU7B">
                <ref role="3cqZAo" node="7Qh4dIZrS0t" resolve="createScriptResult" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="7Qh4dIZrS0M" role="3cqZAp" />
        <node concept="3J1_TO" id="7Qh4dIZrS0O" role="3cqZAp">
          <node concept="3clFbS" id="7Qh4dIZrS0P" role="1zxBo7">
            <node concept="3clFbF" id="7Qh4dIZrS0Q" role="3cqZAp">
              <node concept="2YIFZM" id="7Qh4dIZrS0R" role="3clFbG">
                <ref role="1Pybhc" node="5NwFio4S_lA" resolve="GitConfigUtilWrapped" />
                <ref role="37wK5l" node="5NwFio4S_DI" resolve="setValue" />
                <node concept="37vLTw" id="7Qh4dIZrS0S" role="37wK5m">
                  <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                </node>
                <node concept="2OqwBi" id="7Qh4dIZrVpp" role="37wK5m">
                  <node concept="37vLTw" id="7Qh4dIZrVpq" role="2Oq$k0">
                    <ref role="3cqZAo" node="7Qh4dIZrNMs" resolve="vcsRoot" />
                  </node>
                  <node concept="liA8E" id="7Qh4dIZrVpr" role="2OqNvi">
                    <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                  </node>
                </node>
                <node concept="37vLTw" id="7Qh4dIZrS0W" role="37wK5m">
                  <ref role="3cqZAo" node="1v1P0T11VcO" resolve="MERGE_DRIVER_NAME" />
                </node>
                <node concept="37vLTw" id="1v1P0T12tQS" role="37wK5m">
                  <ref role="3cqZAo" node="1v1P0T125EE" resolve="MERGE_DRIVER_TITLE" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="7Qh4dIZrS0Z" role="3cqZAp">
              <node concept="2YIFZM" id="7Qh4dIZrS10" role="3clFbG">
                <ref role="1Pybhc" node="5NwFio4S_lA" resolve="GitConfigUtilWrapped" />
                <ref role="37wK5l" node="5NwFio4S_DI" resolve="setValue" />
                <node concept="37vLTw" id="7Qh4dIZrS11" role="37wK5m">
                  <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                </node>
                <node concept="2OqwBi" id="7Qh4dIZrVva" role="37wK5m">
                  <node concept="37vLTw" id="7Qh4dIZrVvb" role="2Oq$k0">
                    <ref role="3cqZAo" node="7Qh4dIZrNMs" resolve="vcsRoot" />
                  </node>
                  <node concept="liA8E" id="7Qh4dIZrVvc" role="2OqNvi">
                    <ref role="37wK5l" to="jlcv:~VcsRoot.getPath()" resolve="getPath" />
                  </node>
                </node>
                <node concept="37vLTw" id="7Qh4dIZrS15" role="37wK5m">
                  <ref role="3cqZAo" node="1v1P0T11TOW" resolve="MERGE_DRIVER" />
                </node>
                <node concept="37vLTw" id="7Qh4dIZrS16" role="37wK5m">
                  <ref role="3cqZAo" node="7Qh4dIZrvBb" resolve="mpsMergeDriver" />
                </node>
              </node>
            </node>
            <node concept="3cpWs6" id="7Qh4dIZrS1a" role="3cqZAp">
              <node concept="Rm8GO" id="7Qh4dIZrS1b" role="3cqZAk">
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="7Qh4dIZrS1c" role="1zxBo5">
            <node concept="XOnhg" id="7Qh4dIZrS1s" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="xvs04dIfMa" role="1tU5fm">
                <node concept="3uibUv" id="7Qh4dIZrS1t" role="nSUat">
                  <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="7Qh4dIZrS1d" role="1zc67A">
              <node concept="RRSsy" id="7Qh4dIZrS1e" role="3cqZAp">
                <property role="RRSoG" value="gZ5fksE/warn" />
                <node concept="Xl_RD" id="7Qh4dIZrS1f" role="RRSoy">
                  <property role="Xl_RC" value="Can't set value" />
                </node>
                <node concept="37vLTw" id="7Qh4dIZrS1g" role="RRSow">
                  <ref role="3cqZAo" node="7Qh4dIZrS1s" resolve="e" />
                </node>
              </node>
              <node concept="3clFbF" id="7Qh4dIZrS1h" role="3cqZAp">
                <node concept="2YIFZM" id="7Qh4dIZrS1i" role="3clFbG">
                  <ref role="37wK5l" to="jkm4:~Messages.showErrorDialog(com.intellij.openapi.project.Project,java.lang.String,java.lang.String)" resolve="showErrorDialog" />
                  <ref role="1Pybhc" to="jkm4:~Messages" resolve="Messages" />
                  <node concept="37vLTw" id="7Qh4dIZrS1j" role="37wK5m">
                    <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                  </node>
                  <node concept="3cpWs3" id="7Qh4dIZrS1k" role="37wK5m">
                    <node concept="2OqwBi" id="7Qh4dIZrS1l" role="3uHU7w">
                      <node concept="37vLTw" id="7Qh4dIZrS1m" role="2Oq$k0">
                        <ref role="3cqZAo" node="7Qh4dIZrS1s" resolve="e" />
                      </node>
                      <node concept="liA8E" id="7Qh4dIZrS1n" role="2OqNvi">
                        <ref role="37wK5l" to="jlcw:~VcsException.getMessage()" resolve="getMessage" />
                      </node>
                    </node>
                    <node concept="Xl_RD" id="7Qh4dIZrS1o" role="3uHU7B">
                      <property role="Xl_RC" value="Can't set up Git merge driver: " />
                    </node>
                  </node>
                  <node concept="Xl_RD" id="7Qh4dIZrS1p" role="37wK5m">
                    <property role="Xl_RC" value="Git Merge Driver Installer" />
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="7Qh4dIZrS1q" role="3cqZAp">
                <node concept="Rm8GO" id="7Qh4dIZrS1r" role="3cqZAk">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="7Qh4dIZrK8W" role="1B3o_S" />
      <node concept="3uibUv" id="7Qh4dIZrLhO" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
    </node>
    <node concept="2tJIrI" id="686lcMJ$SFD" role="jymVt" />
    <node concept="3clFb_" id="4sODTkdev5G" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getActionTitle" />
      <node concept="17QB3L" id="4sODTkdev5H" role="3clF45" />
      <node concept="3Tm1VV" id="4sODTkdev5I" role="1B3o_S" />
      <node concept="3clFbS" id="4sODTkdev5J" role="3clF47">
        <node concept="3cpWs8" id="686lcMJxI0X" role="3cqZAp">
          <node concept="3cpWsn" id="686lcMJxI0Y" role="3cpWs9">
            <property role="TrG5h" value="statuses" />
            <node concept="_YKpA" id="686lcMJxHq9" role="1tU5fm">
              <node concept="3uibUv" id="686lcMJxHqc" role="_ZDj9">
                <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
            <node concept="1rXfSq" id="686lcMJxI0Z" role="33vP2m">
              <ref role="37wK5l" node="686lcMJznug" resolve="getAllStates" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="4sODTkdev5K" role="3cqZAp">
          <node concept="3cpWs3" id="686lcMJxQ5R" role="3clFbG">
            <node concept="2YIFZM" id="7Qh4dIZtfGz" role="3uHU7w">
              <ref role="37wK5l" to="18ew:~NameUtil.formatNumericalString(int,java.lang.String)" resolve="formatNumericalString" />
              <ref role="1Pybhc" to="18ew:~NameUtil" resolve="NameUtil" />
              <node concept="2OqwBi" id="686lcMJxFey" role="37wK5m">
                <node concept="37vLTw" id="686lcMJxI10" role="2Oq$k0">
                  <ref role="3cqZAo" node="686lcMJxI0Y" resolve="statuses" />
                </node>
                <node concept="34oBXx" id="686lcMJxGD8" role="2OqNvi" />
              </node>
              <node concept="Xl_RD" id="7Qh4dIZtfG_" role="37wK5m">
                <property role="Xl_RC" value="repository" />
              </node>
            </node>
            <node concept="3cpWs3" id="7Qh4dIZtfBR" role="3uHU7B">
              <node concept="3cpWs3" id="686lcMJxNQT" role="3uHU7B">
                <node concept="Xl_RD" id="4sODTkdev5L" role="3uHU7B">
                  <property role="Xl_RC" value="Git merge driver and settings for " />
                </node>
                <node concept="2OqwBi" id="686lcMJxP6D" role="3uHU7w">
                  <node concept="2OqwBi" id="686lcMJxP6E" role="2Oq$k0">
                    <node concept="37vLTw" id="686lcMJxP6F" role="2Oq$k0">
                      <ref role="3cqZAo" node="686lcMJxI0Y" resolve="statuses" />
                    </node>
                    <node concept="3zZkjj" id="686lcMJxP6G" role="2OqNvi">
                      <node concept="1bVj0M" id="686lcMJxP6H" role="23t8la">
                        <node concept="3clFbS" id="686lcMJxP6I" role="1bW5cS">
                          <node concept="3clFbF" id="686lcMJxP6J" role="3cqZAp">
                            <node concept="3y3z36" id="686lcMJxP6K" role="3clFbG">
                              <node concept="37vLTw" id="686lcMJxP6L" role="3uHU7B">
                                <ref role="3cqZAo" node="5W7E4fV0XTg" resolve="it" />
                              </node>
                              <node concept="Rm8GO" id="686lcMJxP6M" role="3uHU7w">
                                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="gl6BB" id="5W7E4fV0XTg" role="1bW2Oz">
                          <property role="TrG5h" value="it" />
                          <node concept="2jxLKc" id="5W7E4fV0XTh" role="1tU5fm" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="34oBXx" id="686lcMJxP6P" role="2OqNvi" />
                </node>
              </node>
              <node concept="Xl_RD" id="686lcMJxRpO" role="3uHU7w">
                <property role="Xl_RC" value=" out of " />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_U_1b" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="63ZcAL22crE" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getAffectedVcsName" />
      <node concept="17QB3L" id="63ZcAL22crL" role="3clF45" />
      <node concept="3Tm1VV" id="63ZcAL22crG" role="1B3o_S" />
      <node concept="3clFbS" id="63ZcAL22crH" role="3clF47">
        <node concept="3clFbF" id="63ZcAL22crM" role="3cqZAp">
          <node concept="Xl_RD" id="63ZcAL22crN" role="3clFbG">
            <property role="Xl_RC" value="Git" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_U_1a" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="1crbmp8Of6i">
    <property role="TrG5h" value="AbstractInstaller" />
    <property role="3GE5qa" value="installers" />
    <property role="1sVAO0" value="true" />
    <node concept="312cEg" id="1crbmp8Of6C" role="jymVt">
      <property role="TrG5h" value="myProject" />
      <node concept="3Tmbuc" id="1crbmp8Oh_p" role="1B3o_S" />
      <node concept="3uibUv" id="1crbmp8Of6F" role="1tU5fm">
        <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
      </node>
    </node>
    <node concept="3clFbW" id="1crbmp8Of6J" role="jymVt">
      <node concept="3cqZAl" id="1crbmp8Of6K" role="3clF45" />
      <node concept="3clFbS" id="1crbmp8Of6L" role="3clF47">
        <node concept="3clFbF" id="1crbmp8Of6O" role="3cqZAp">
          <node concept="37vLTI" id="1crbmp8Of6Q" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxglkfL" role="37vLTx">
              <ref role="3cqZAo" node="1crbmp8Of6M" resolve="project" />
            </node>
            <node concept="37vLTw" id="2BHiRxeu_7F" role="37vLTJ">
              <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="1crbmp8Of6M" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="1crbmp8Of6N" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
        <node concept="2AHcQZ" id="1crbmp8Oh$1" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="3Tmbuc" id="1crbmp8Ohxo" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="1crbmp8Of6X" role="jymVt">
      <property role="TrG5h" value="getCurrentState" />
      <node concept="3uibUv" id="1crbmp8Of70" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3clFbS" id="1crbmp8Of6Z" role="3clF47">
        <node concept="3clFbF" id="1crbmp8Of7m" role="3cqZAp">
          <node concept="1rXfSq" id="4hiugqyzcN1" role="3clFbG">
            <ref role="37wK5l" node="1crbmp8Of75" resolve="install" />
            <node concept="3clFbT" id="1crbmp8Of7o" role="37wK5m">
              <property role="3clFbU" value="true" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="1crbmp8Of7a" role="1B3o_S" />
      <node concept="2AHcQZ" id="1crbmp8Oh$0" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
    </node>
    <node concept="3clFb_" id="1crbmp8Of71" role="jymVt">
      <property role="TrG5h" value="install" />
      <node concept="3uibUv" id="1crbmp8Of74" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3clFbS" id="1crbmp8Of73" role="3clF47">
        <node concept="3clFbF" id="1crbmp8Of7f" role="3cqZAp">
          <node concept="1rXfSq" id="4hiugqyz39O" role="3clFbG">
            <ref role="37wK5l" node="1crbmp8Of75" resolve="install" />
            <node concept="3clFbT" id="1crbmp8Of7h" role="37wK5m">
              <property role="3clFbU" value="false" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="1crbmp8Of79" role="1B3o_S" />
      <node concept="2AHcQZ" id="1crbmp8OhzZ" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
    </node>
    <node concept="3clFb_" id="1crbmp8Of75" role="jymVt">
      <property role="1EzhhJ" value="true" />
      <property role="TrG5h" value="install" />
      <node concept="3uibUv" id="1crbmp8Of7c" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3clFbS" id="1crbmp8Of77" role="3clF47" />
      <node concept="3Tmbuc" id="1crbmp8Of78" role="1B3o_S" />
      <node concept="37vLTG" id="1crbmp8Of7d" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="1crbmp8Of7e" role="1tU5fm" />
      </node>
      <node concept="2AHcQZ" id="1crbmp8OhzY" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
    </node>
    <node concept="3clFb_" id="4sODTkdev5z" role="jymVt">
      <property role="1EzhhJ" value="true" />
      <property role="TrG5h" value="getActionTitle" />
      <node concept="17QB3L" id="4sODTkdev5C" role="3clF45" />
      <node concept="3clFbS" id="4sODTkdev5_" role="3clF47" />
      <node concept="3Tm1VV" id="4sODTkdev5A" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="71_7HOKWg9n" role="jymVt">
      <property role="TrG5h" value="getActionTooltip" />
      <node concept="17QB3L" id="71_7HOKWg9r" role="3clF45" />
      <node concept="3clFbS" id="71_7HOKWg9p" role="3clF47">
        <node concept="3clFbF" id="71_7HOKWg9s" role="3cqZAp">
          <node concept="10Nm6u" id="71_7HOKWg9t" role="3clFbG" />
        </node>
      </node>
      <node concept="3Tm1VV" id="71_7HOKWg9q" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="63ZcAL22cl_" role="jymVt">
      <property role="1EzhhJ" value="true" />
      <property role="TrG5h" value="getAffectedVcsName" />
      <node concept="17QB3L" id="63ZcAL22cs2" role="3clF45" />
      <node concept="3clFbS" id="63ZcAL22clB" role="3clF47" />
      <node concept="3Tm1VV" id="63ZcAL22clC" role="1B3o_S" />
    </node>
    <node concept="Qs71p" id="1crbmp8Of6p" role="jymVt">
      <property role="TrG5h" value="State" />
      <node concept="QsSxf" id="1crbmp8Of6q" role="Qtgdg">
        <property role="TrG5h" value="NOT_INSTALLED" />
        <ref role="37wK5l" node="1crbmp8Of6t" resolve="AbstractInstaller.State" />
      </node>
      <node concept="QsSxf" id="1crbmp8Of6r" role="Qtgdg">
        <property role="TrG5h" value="OUTDATED" />
        <ref role="37wK5l" node="1crbmp8Of6t" resolve="AbstractInstaller.State" />
      </node>
      <node concept="QsSxf" id="1crbmp8Of6s" role="Qtgdg">
        <property role="TrG5h" value="INSTALLED" />
        <ref role="37wK5l" node="1crbmp8Of6t" resolve="AbstractInstaller.State" />
      </node>
      <node concept="QsSxf" id="SERxxViwH9" role="Qtgdg">
        <property role="TrG5h" value="NOT_ENABLED" />
        <ref role="37wK5l" node="1crbmp8Of6t" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3Tm1VV" id="1crbmp8Of6x" role="1B3o_S" />
      <node concept="3clFbW" id="1crbmp8Of6t" role="jymVt">
        <node concept="3cqZAl" id="1crbmp8Of6u" role="3clF45" />
        <node concept="3clFbS" id="1crbmp8Of6w" role="3clF47" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="SsZOqrQPff">
    <property role="TrG5h" value="CommandLineGenerator" />
    <node concept="3Tm1VV" id="SsZOqrQPfg" role="1B3o_S" />
    <node concept="3clFbW" id="SsZOqrQPfh" role="jymVt">
      <node concept="3cqZAl" id="SsZOqrQPfi" role="3clF45" />
      <node concept="3Tm6S6" id="SsZOqrQPfl" role="1B3o_S" />
      <node concept="3clFbS" id="SsZOqrQPfk" role="3clF47" />
    </node>
    <node concept="2YIFZL" id="SsZOqrQPfm" role="jymVt">
      <property role="TrG5h" value="getCommandLine" />
      <node concept="17QB3L" id="SsZOqrQPfn" role="3clF45" />
      <node concept="3Tm1VV" id="SsZOqrQPfo" role="1B3o_S" />
      <node concept="3clFbS" id="SsZOqrQPfp" role="3clF47">
        <node concept="3cpWs8" id="2CUenDktZFX" role="3cqZAp">
          <node concept="3cpWsn" id="2CUenDktZFY" role="3cpWs9">
            <property role="TrG5h" value="classpathString" />
            <node concept="17QB3L" id="fZ9ka7Z0kC" role="1tU5fm" />
            <node concept="3cpWs3" id="28MT2wbNOq3" role="33vP2m">
              <node concept="1Xhbcc" id="28MT2wbNOq6" role="3uHU7w">
                <property role="1XhdNS" value="*" />
              </node>
              <node concept="3cpWs3" id="28MT2wbNOps" role="3uHU7B">
                <node concept="2OqwBi" id="7cEItjJEHFW" role="3uHU7B">
                  <node concept="2YIFZM" id="7cEItjJEHFB" role="2Oq$k0">
                    <ref role="37wK5l" node="7cEItjJEuSx" resolve="getInstance" />
                    <ref role="1Pybhc" node="fZ9ka7YMG8" resolve="MergeDriverPacker" />
                  </node>
                  <node concept="liA8E" id="7cEItjJEHG8" role="2OqNvi">
                    <ref role="37wK5l" node="7cEItjJE$1J" resolve="getPath" />
                  </node>
                </node>
                <node concept="10M0yZ" id="28MT2wbNOpC" role="3uHU7w">
                  <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                  <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="6HWlasQQiaq" role="3cqZAp">
          <node concept="3cpWsn" id="6HWlasQQiar" role="3cpWs9">
            <property role="TrG5h" value="javaExecutable" />
            <node concept="17QB3L" id="6HWlasQQias" role="1tU5fm" />
            <node concept="3cpWs3" id="6HWlasQQiaE" role="33vP2m">
              <node concept="3cpWs3" id="6HWlasQQiaF" role="3uHU7B">
                <node concept="3cpWs3" id="6HWlasQQiaG" role="3uHU7B">
                  <node concept="3cpWs3" id="6HWlasQQiaH" role="3uHU7B">
                    <node concept="2YIFZM" id="6HWlasQQiaK" role="3uHU7B">
                      <ref role="37wK5l" to="wyt6:~System.getProperty(java.lang.String)" resolve="getProperty" />
                      <ref role="1Pybhc" to="wyt6:~System" resolve="System" />
                      <node concept="Xl_RD" id="6HWlasQQiaL" role="37wK5m">
                        <property role="Xl_RC" value="java.home" />
                      </node>
                    </node>
                    <node concept="10M0yZ" id="6HWlasQQiaM" role="3uHU7w">
                      <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                      <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                    </node>
                  </node>
                  <node concept="Xl_RD" id="6HWlasQQiaN" role="3uHU7w">
                    <property role="Xl_RC" value="bin" />
                  </node>
                </node>
                <node concept="10M0yZ" id="6HWlasQQiaO" role="3uHU7w">
                  <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                  <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                </node>
              </node>
              <node concept="Xl_RD" id="6HWlasQQiaP" role="3uHU7w">
                <property role="Xl_RC" value="java" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="4vuhNJsCPG" role="3cqZAp">
          <node concept="3clFbS" id="4vuhNJsCPH" role="3clFbx">
            <node concept="3clFbF" id="4vuhNJsCPL" role="3cqZAp">
              <node concept="37vLTI" id="4vuhNJsCQ0" role="3clFbG">
                <node concept="1rXfSq" id="4hiugqyssB5" role="37vLTx">
                  <ref role="37wK5l" node="4vuhNJsCPR" resolve="adaptPathForMsysGit" />
                  <node concept="3cpWs3" id="4vuhNJsCQ4" role="37wK5m">
                    <node concept="37vLTw" id="3GM_nagTwFw" role="3uHU7B">
                      <ref role="3cqZAo" node="6HWlasQQiar" resolve="javaExecutable" />
                    </node>
                    <node concept="Xl_RD" id="4vuhNJsCPQ" role="3uHU7w">
                      <property role="Xl_RC" value=".exe" />
                    </node>
                  </node>
                </node>
                <node concept="37vLTw" id="3GM_nagTzU5" role="37vLTJ">
                  <ref role="3cqZAo" node="6HWlasQQiar" resolve="javaExecutable" />
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="hp26lHicgW" role="3cqZAp">
              <node concept="37vLTI" id="hp26lHicos" role="3clFbG">
                <node concept="3cpWs3" id="hp26lHicCF" role="37vLTx">
                  <node concept="Xl_RD" id="hp26lHicH9" role="3uHU7w">
                    <property role="Xl_RC" value=";" />
                  </node>
                  <node concept="37vLTw" id="hp26lHicyx" role="3uHU7B">
                    <ref role="3cqZAo" node="2CUenDktZFY" resolve="classpathString" />
                  </node>
                </node>
                <node concept="37vLTw" id="hp26lHicgU" role="37vLTJ">
                  <ref role="3cqZAo" node="2CUenDktZFY" resolve="classpathString" />
                </node>
              </node>
            </node>
          </node>
          <node concept="10M0yZ" id="4vuhNJsCPK" role="3clFbw">
            <ref role="3cqZAo" to="zn9m:~SystemInfo.isWindows" resolve="isWindows" />
            <ref role="1PxDUh" to="zn9m:~SystemInfo" resolve="SystemInfo" />
          </node>
        </node>
        <node concept="3cpWs8" id="4jYbjM1SmIy" role="3cqZAp">
          <node concept="3cpWsn" id="4jYbjM1SmIz" role="3cpWs9">
            <property role="TrG5h" value="escapedLogPath" />
            <node concept="17QB3L" id="4jYbjM1SmIK" role="1tU5fm" />
            <node concept="2OqwBi" id="4jYbjM1SmI_" role="33vP2m">
              <node concept="1eOMI4" id="4jYbjM1SmIA" role="2Oq$k0">
                <node concept="3cpWs3" id="4jYbjM1SmIB" role="1eOMHV">
                  <node concept="Xl_RD" id="4jYbjM1SmIC" role="3uHU7w">
                    <property role="Xl_RC" value="mergedriver.log" />
                  </node>
                  <node concept="3cpWs3" id="4jYbjM1SmID" role="3uHU7B">
                    <node concept="2YIFZM" id="4jYbjM1SmIE" role="3uHU7B">
                      <ref role="37wK5l" to="bd8o:~PathManager.getLogPath()" resolve="getLogPath" />
                      <ref role="1Pybhc" to="bd8o:~PathManager" resolve="PathManager" />
                    </node>
                    <node concept="10M0yZ" id="4jYbjM1SmIF" role="3uHU7w">
                      <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                      <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="liA8E" id="4jYbjM1SmIG" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.replace(java.lang.CharSequence,java.lang.CharSequence)" resolve="replace" />
                <node concept="Xl_RD" id="4jYbjM1SmIH" role="37wK5m">
                  <property role="Xl_RC" value="\\" />
                </node>
                <node concept="Xl_RD" id="4jYbjM1SmII" role="37wK5m">
                  <property role="Xl_RC" value="\\\\" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="4jYbjM1SmIf" role="3cqZAp">
          <node concept="2YIFZM" id="4jYbjM1SmIg" role="3cqZAk">
            <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
            <ref role="37wK5l" to="wyt6:~String.format(java.lang.String,java.lang.Object...)" resolve="format" />
            <node concept="Xl_RD" id="4jYbjM1SmIh" role="37wK5m">
              <property role="Xl_RC" value="\&quot;%s\&quot; -ea -D%s=\&quot;%s\&quot; -cp \&quot;%s\&quot; %s" />
            </node>
            <node concept="37vLTw" id="3GM_nagTsnE" role="37wK5m">
              <ref role="3cqZAo" node="6HWlasQQiar" resolve="javaExecutable" />
            </node>
            <node concept="10M0yZ" id="4jYbjM1SmIj" role="37wK5m">
              <ref role="1PxDUh" to="4gyo:2TzypFyLI5d" resolve="MergeDriverMain" />
              <ref role="3cqZAo" to="4gyo:2TzypFyLI5q" resolve="LOG_PROPERTY" />
            </node>
            <node concept="37vLTw" id="3GM_nagTBCs" role="37wK5m">
              <ref role="3cqZAo" node="4jYbjM1SmIz" resolve="escapedLogPath" />
            </node>
            <node concept="37vLTw" id="3GM_nagTA0s" role="37wK5m">
              <ref role="3cqZAo" node="2CUenDktZFY" resolve="classpathString" />
            </node>
            <node concept="2OqwBi" id="4jYbjM1SmIv" role="37wK5m">
              <node concept="3VsKOn" id="4jYbjM1SmIw" role="2Oq$k0">
                <ref role="3VsUkX" to="4gyo:2TzypFyLI5d" resolve="MergeDriverMain" />
              </node>
              <node concept="liA8E" id="4jYbjM1SmIx" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~Class.getName()" resolve="getName" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="4vuhNJs_bk" role="3clF46">
        <property role="TrG5h" value="vcs" />
        <node concept="10Oyi0" id="4vuhNJs_bl" role="1tU5fm" />
      </node>
    </node>
    <node concept="2YIFZL" id="4vuhNJsCPR" role="jymVt">
      <property role="TrG5h" value="adaptPathForMsysGit" />
      <node concept="17QB3L" id="4vuhNJsCPW" role="3clF45" />
      <node concept="3clFbS" id="4vuhNJsCPU" role="3clF47">
        <node concept="3clFbF" id="4vuhNJsCQd" role="3cqZAp">
          <node concept="2OqwBi" id="4vuhNJsCQn" role="3clFbG">
            <node concept="2OqwBi" id="4vuhNJsCQf" role="2Oq$k0">
              <node concept="37vLTw" id="2BHiRxgm_s5" role="2Oq$k0">
                <ref role="3cqZAo" node="4vuhNJsCPX" resolve="path" />
              </node>
              <node concept="liA8E" id="4vuhNJsCQj" role="2OqNvi">
                <ref role="37wK5l" to="wyt6:~String.replaceFirst(java.lang.String,java.lang.String)" resolve="replaceFirst" />
                <node concept="Xl_RD" id="4vuhNJsCQk" role="37wK5m">
                  <property role="Xl_RC" value="^(\\w):\\\\" />
                </node>
                <node concept="Xl_RD" id="4vuhNJsCQm" role="37wK5m">
                  <property role="Xl_RC" value="/$1/" />
                </node>
              </node>
            </node>
            <node concept="liA8E" id="4vuhNJsCQr" role="2OqNvi">
              <ref role="37wK5l" to="wyt6:~String.replace(char,char)" resolve="replace" />
              <node concept="1Xhbcc" id="4vuhNJsDaB" role="37wK5m">
                <property role="1XhdNS" value="\\" />
              </node>
              <node concept="1Xhbcc" id="4vuhNJsDaD" role="37wK5m">
                <property role="1XhdNS" value="/" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="4vuhNJsCPX" role="3clF46">
        <property role="TrG5h" value="path" />
        <node concept="17QB3L" id="4vuhNJsCPY" role="1tU5fm" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="4C1Obq304LK">
    <property role="TrG5h" value="ScriptGenerator" />
    <property role="3GE5qa" value="installers" />
    <node concept="Wx3nA" id="4C1Obq305j9" role="jymVt">
      <property role="TrG5h" value="GIT" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm1VV" id="4C1Obq305kX" role="1B3o_S" />
      <node concept="10Oyi0" id="4C1Obq305jc" role="1tU5fm" />
      <node concept="3cmrfG" id="4C1Obq305je" role="33vP2m">
        <property role="3cmrfH" value="1" />
      </node>
    </node>
    <node concept="3clFbW" id="4C1Obq304LM" role="jymVt">
      <node concept="3cqZAl" id="4C1Obq304LN" role="3clF45" />
      <node concept="3Tm6S6" id="4C1Obq304LQ" role="1B3o_S" />
      <node concept="3clFbS" id="4C1Obq304LP" role="3clF47" />
    </node>
    <node concept="2YIFZL" id="4C1Obq304LR" role="jymVt">
      <property role="TrG5h" value="generateScript" />
      <node concept="37vLTG" id="4C1Obq304O9" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="4C1Obq304Ob" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="37vLTG" id="7zbsrrx2Kzi" role="3clF46">
        <property role="TrG5h" value="filetype" />
        <node concept="17QB3L" id="7zbsrrx2Su5" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="4C1Obq305jj" role="3clF46">
        <property role="TrG5h" value="vcs" />
        <node concept="10Oyi0" id="4C1Obq305jl" role="1tU5fm" />
      </node>
      <node concept="37vLTG" id="4C1Obq304LV" role="3clF46">
        <property role="TrG5h" value="scriptFile" />
        <node concept="3uibUv" id="4C1Obq304LX" role="1tU5fm">
          <ref role="3uigEE" to="guwi:~File" resolve="File" />
        </node>
      </node>
      <node concept="37vLTG" id="4C1Obq304LY" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="4C1Obq304M0" role="1tU5fm" />
      </node>
      <node concept="3uibUv" id="4C1Obq304O6" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3Tm1VV" id="4C1Obq304LT" role="1B3o_S" />
      <node concept="3clFbS" id="4C1Obq304LU" role="3clF47">
        <node concept="3cpWs8" id="4iQYLdrOvRa" role="3cqZAp">
          <node concept="3cpWsn" id="4iQYLdrOvRb" role="3cpWs9">
            <property role="TrG5h" value="buildstring" />
            <property role="3TUv4t" value="true" />
            <node concept="17QB3L" id="4iQYLdrOvRc" role="1tU5fm" />
            <node concept="3cpWs3" id="4iQYLdrOvRt" role="33vP2m">
              <node concept="Xl_RD" id="4iQYLdrOvRe" role="3uHU7B">
                <property role="Xl_RC" value="build=" />
              </node>
              <node concept="2OqwBi" id="4iQYLdrOvRw" role="3uHU7w">
                <node concept="2OqwBi" id="4iQYLdrOvRx" role="2Oq$k0">
                  <node concept="2YIFZM" id="4iQYLdrOvRy" role="2Oq$k0">
                    <ref role="1Pybhc" to="bd8o:~ApplicationInfo" resolve="ApplicationInfo" />
                    <ref role="37wK5l" to="bd8o:~ApplicationInfo.getInstance()" resolve="getInstance" />
                  </node>
                  <node concept="liA8E" id="4iQYLdrOvRz" role="2OqNvi">
                    <ref role="37wK5l" to="bd8o:~ApplicationInfo.getBuild()" resolve="getBuild" />
                  </node>
                </node>
                <node concept="liA8E" id="4iQYLdrOvRC" role="2OqNvi">
                  <ref role="37wK5l" to="zn9m:~BuildNumber.asString()" resolve="asString" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="4C1Obq304M5" role="3cqZAp">
          <node concept="3cpWsn" id="4C1Obq304M6" role="3cpWs9">
            <property role="TrG5h" value="lines" />
            <node concept="10Q1$e" id="4C1Obq304M7" role="1tU5fm">
              <node concept="17QB3L" id="4C1Obq304M8" role="10Q1$1" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="4C1Obq305jD" role="3cqZAp">
          <node concept="3clFbS" id="4C1Obq305jE" role="3clFbx">
            <node concept="3clFbF" id="4C1Obq304Mr" role="3cqZAp">
              <node concept="37vLTI" id="4C1Obq304Ms" role="3clFbG">
                <node concept="2ShNRf" id="4C1Obq304Mt" role="37vLTx">
                  <node concept="3g6Rrh" id="4C1Obq304Mu" role="2ShVmc">
                    <node concept="17QB3L" id="4C1Obq304Mv" role="3g7fb8" />
                    <node concept="Xl_RD" id="4C1Obq304Mw" role="3g7hyw">
                      <property role="Xl_RC" value="#/bin/sh" />
                    </node>
                    <node concept="3cpWs3" id="2oKg$XjDFuO" role="3g7hyw">
                      <node concept="37vLTw" id="3GM_nagTvIM" role="3uHU7w">
                        <ref role="3cqZAo" node="4iQYLdrOvRb" resolve="buildstring" />
                      </node>
                      <node concept="Xl_RD" id="2oKg$XjDFuz" role="3uHU7B">
                        <property role="Xl_RC" value="# " />
                      </node>
                    </node>
                    <node concept="2YIFZM" id="4C1Obq304Mx" role="3g7hyw">
                      <ref role="1Pybhc" to="wyt6:~String" resolve="String" />
                      <ref role="37wK5l" to="wyt6:~String.format(java.lang.String,java.lang.Object...)" resolve="format" />
                      <node concept="3cpWs3" id="7zbsrrx3Gqr" role="37wK5m">
                        <node concept="Xl_RD" id="7zbsrrx3zD0" role="3uHU7w">
                          <property role="Xl_RC" value=" $1 $2 $3 $4" />
                        </node>
                        <node concept="3cpWs3" id="7zbsrrx420a" role="3uHU7B">
                          <node concept="10M0yZ" id="7zbsrrx46wx" role="3uHU7w">
                            <ref role="1PxDUh" to="4gyo:2TzypFyLI5d" resolve="MergeDriverMain" />
                            <ref role="3cqZAo" to="4gyo:2TzypFyLIb4" resolve="GIT_OPTION" />
                          </node>
                          <node concept="3cpWs3" id="7zbsrrx3Tqa" role="3uHU7B">
                            <node concept="3cpWs3" id="7zbsrrx3zCS" role="3uHU7B">
                              <node concept="Xl_RD" id="7zbsrrx3zCY" role="3uHU7B">
                                <property role="Xl_RC" value="%s " />
                              </node>
                              <node concept="37vLTw" id="7zbsrrx3LlV" role="3uHU7w">
                                <ref role="3cqZAo" node="7zbsrrx2Kzi" resolve="filetype" />
                              </node>
                            </node>
                            <node concept="Xl_RD" id="7zbsrrx3Tqj" role="3uHU7w">
                              <property role="Xl_RC" value=" " />
                            </node>
                          </node>
                        </node>
                      </node>
                      <node concept="2YIFZM" id="4C1Obq304Mz" role="37wK5m">
                        <ref role="37wK5l" node="SsZOqrQPfm" resolve="getCommandLine" />
                        <ref role="1Pybhc" node="SsZOqrQPff" resolve="CommandLineGenerator" />
                        <node concept="37vLTw" id="2BHiRxeoj5a" role="37wK5m">
                          <ref role="3cqZAo" node="4C1Obq305j9" resolve="GIT" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
                <node concept="37vLTw" id="3GM_nagTx4q" role="37vLTJ">
                  <ref role="3cqZAo" node="4C1Obq304M6" resolve="lines" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbC" id="4C1Obq305jI" role="3clFbw">
            <node concept="37vLTw" id="2BHiRxeoq7F" role="3uHU7B">
              <ref role="3cqZAo" node="4C1Obq305j9" resolve="GIT" />
            </node>
            <node concept="37vLTw" id="2BHiRxghgBk" role="3uHU7w">
              <ref role="3cqZAo" node="4C1Obq305jj" resolve="vcs" />
            </node>
          </node>
          <node concept="9aQIb" id="4C1Obq305kn" role="9aQIa">
            <node concept="3clFbS" id="4C1Obq305ko" role="9aQI4">
              <node concept="YS8fn" id="4C1Obq305kp" role="3cqZAp">
                <node concept="2ShNRf" id="4C1Obq305kr" role="YScLw">
                  <node concept="1pGfFk" id="4C1Obq305kt" role="2ShVmc">
                    <ref role="37wK5l" to="wyt6:~IllegalArgumentException.&lt;init&gt;()" resolve="IllegalArgumentException" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="4C1Obq304MA" role="3cqZAp">
          <node concept="3clFbS" id="4C1Obq304MB" role="1zxBo7">
            <node concept="3clFbJ" id="4C1Obq304MC" role="3cqZAp">
              <node concept="3clFbS" id="4C1Obq304MD" role="3clFbx">
                <node concept="3clFbJ" id="4C1Obq304ME" role="3cqZAp">
                  <node concept="3clFbS" id="4C1Obq304MF" role="3clFbx">
                    <node concept="3cpWs8" id="4C1Obq304MG" role="3cqZAp">
                      <node concept="3cpWsn" id="4C1Obq304MH" role="3cpWs9">
                        <property role="TrG5h" value="linesInFile" />
                        <node concept="_YKpA" id="4C1Obq304MI" role="1tU5fm">
                          <node concept="17QB3L" id="4C1Obq304MJ" role="_ZDj9" />
                        </node>
                        <node concept="2YIFZM" id="4C1Obq304MK" role="33vP2m">
                          <ref role="1Pybhc" to="unno:4Lyu3ZyPncf" resolve="StringsIO" />
                          <ref role="37wK5l" to="unno:4Lyu3ZyPncg" resolve="readLines" />
                          <node concept="37vLTw" id="2BHiRxgl1PM" role="37wK5m">
                            <ref role="3cqZAo" node="4C1Obq304LV" resolve="scriptFile" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="3clFbJ" id="4C1Obq304MM" role="3cqZAp">
                      <node concept="3clFbS" id="4C1Obq304MN" role="3clFbx">
                        <node concept="1Dw8fO" id="4C1Obq304MO" role="3cqZAp">
                          <node concept="3clFbS" id="4C1Obq304MP" role="2LFqv$">
                            <node concept="3clFbJ" id="4C1Obq304MQ" role="3cqZAp">
                              <node concept="3clFbS" id="4C1Obq304MR" role="3clFbx">
                                <node concept="3cpWs6" id="4C1Obq304MS" role="3cqZAp">
                                  <node concept="Rm8GO" id="4C1Obq304MT" role="3cqZAk">
                                    <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                                  </node>
                                </node>
                              </node>
                              <node concept="17QLQc" id="4C1Obq304MU" role="3clFbw">
                                <node concept="1y4W85" id="4C1Obq304MV" role="3uHU7B">
                                  <node concept="37vLTw" id="3GM_nagTspQ" role="1y58nS">
                                    <ref role="3cqZAo" node="4C1Obq304N1" resolve="i" />
                                  </node>
                                  <node concept="37vLTw" id="3GM_nagTsIX" role="1y566C">
                                    <ref role="3cqZAo" node="4C1Obq304MH" resolve="linesInFile" />
                                  </node>
                                </node>
                                <node concept="AH0OO" id="4C1Obq304MY" role="3uHU7w">
                                  <node concept="37vLTw" id="3GM_nagTwle" role="AHEQo">
                                    <ref role="3cqZAo" node="4C1Obq304N1" resolve="i" />
                                  </node>
                                  <node concept="37vLTw" id="3GM_nagTvox" role="AHHXb">
                                    <ref role="3cqZAo" node="4C1Obq304M6" resolve="lines" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                          <node concept="3cpWsn" id="4C1Obq304N1" role="1Duv9x">
                            <property role="TrG5h" value="i" />
                            <node concept="10Oyi0" id="4C1Obq304N2" role="1tU5fm" />
                            <node concept="3cmrfG" id="4C1Obq304N3" role="33vP2m">
                              <property role="3cmrfH" value="0" />
                            </node>
                          </node>
                          <node concept="3eOVzh" id="4C1Obq304N4" role="1Dwp0S">
                            <node concept="2OqwBi" id="4C1Obq304N5" role="3uHU7w">
                              <node concept="37vLTw" id="3GM_nagTA1R" role="2Oq$k0">
                                <ref role="3cqZAo" node="4C1Obq304M6" resolve="lines" />
                              </node>
                              <node concept="1Rwk04" id="4C1Obq304N7" role="2OqNvi" />
                            </node>
                            <node concept="37vLTw" id="3GM_nagTtiX" role="3uHU7B">
                              <ref role="3cqZAo" node="4C1Obq304N1" resolve="i" />
                            </node>
                          </node>
                          <node concept="3uNrnE" id="4C1Obq304N9" role="1Dwrff">
                            <node concept="37vLTw" id="3GM_nagT$dk" role="2$L3a6">
                              <ref role="3cqZAo" node="4C1Obq304N1" resolve="i" />
                            </node>
                          </node>
                        </node>
                        <node concept="3cpWs6" id="4C1Obq304Nb" role="3cqZAp">
                          <node concept="Rm8GO" id="4C1Obq304Nc" role="3cqZAk">
                            <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                            <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                          </node>
                        </node>
                      </node>
                      <node concept="3clFbC" id="4C1Obq304Nd" role="3clFbw">
                        <node concept="2OqwBi" id="4C1Obq304Ne" role="3uHU7w">
                          <node concept="37vLTw" id="3GM_nagTxm3" role="2Oq$k0">
                            <ref role="3cqZAo" node="4C1Obq304M6" resolve="lines" />
                          </node>
                          <node concept="1Rwk04" id="4C1Obq304Ng" role="2OqNvi" />
                        </node>
                        <node concept="2OqwBi" id="4C1Obq304Nh" role="3uHU7B">
                          <node concept="37vLTw" id="3GM_nagT$R6" role="2Oq$k0">
                            <ref role="3cqZAo" node="4C1Obq304MH" resolve="linesInFile" />
                          </node>
                          <node concept="34oBXx" id="4C1Obq304Nj" role="2OqNvi" />
                        </node>
                      </node>
                      <node concept="9aQIb" id="4C1Obq304Nk" role="9aQIa">
                        <node concept="3clFbS" id="4C1Obq304Nl" role="9aQI4">
                          <node concept="3cpWs6" id="4C1Obq304Nm" role="3cqZAp">
                            <node concept="Rm8GO" id="4C1Obq304Nn" role="3cqZAk">
                              <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                              <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="2OqwBi" id="4C1Obq304No" role="3clFbw">
                    <node concept="37vLTw" id="2BHiRxgmLrb" role="2Oq$k0">
                      <ref role="3cqZAo" node="4C1Obq304LV" resolve="scriptFile" />
                    </node>
                    <node concept="liA8E" id="4C1Obq304Nq" role="2OqNvi">
                      <ref role="37wK5l" to="guwi:~File.exists()" resolve="exists" />
                    </node>
                  </node>
                  <node concept="9aQIb" id="4C1Obq304Nr" role="9aQIa">
                    <node concept="3clFbS" id="4C1Obq304Ns" role="9aQI4">
                      <node concept="3cpWs6" id="4C1Obq304Nt" role="3cqZAp">
                        <node concept="Rm8GO" id="4C1Obq304Nu" role="3cqZAk">
                          <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                          <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="37vLTw" id="2BHiRxgkWC7" role="3clFbw">
                <ref role="3cqZAo" node="4C1Obq304LY" resolve="dryRun" />
              </node>
            </node>
            <node concept="3clFbF" id="4C1Obq304Nw" role="3cqZAp">
              <node concept="2YIFZM" id="4C1Obq304Nx" role="3clFbG">
                <ref role="37wK5l" to="unno:4Lyu3ZyPndp" resolve="writeLines" />
                <ref role="1Pybhc" to="unno:4Lyu3ZyPncf" resolve="StringsIO" />
                <node concept="37vLTw" id="2BHiRxglB4H" role="37wK5m">
                  <ref role="3cqZAo" node="4C1Obq304LV" resolve="scriptFile" />
                </node>
                <node concept="2OqwBi" id="4C1Obq304Nz" role="37wK5m">
                  <node concept="37vLTw" id="3GM_nagTyD7" role="2Oq$k0">
                    <ref role="3cqZAo" node="4C1Obq304M6" resolve="lines" />
                  </node>
                  <node concept="39bAoz" id="4C1Obq304N_" role="2OqNvi" />
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="4C1Obq304NA" role="3cqZAp">
              <node concept="3clFbS" id="4C1Obq304NB" role="3clFbx">
                <node concept="YS8fn" id="4C1Obq304NC" role="3cqZAp">
                  <node concept="2ShNRf" id="4C1Obq304ND" role="YScLw">
                    <node concept="1pGfFk" id="4C1Obq304NE" role="2ShVmc">
                      <ref role="37wK5l" to="guwi:~IOException.&lt;init&gt;(java.lang.String)" resolve="IOException" />
                      <node concept="Xl_RD" id="4C1Obq304NF" role="37wK5m">
                        <property role="Xl_RC" value="Can't make script executable" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="1Wc70l" id="4C1Obq304NG" role="3clFbw">
                <node concept="10M0yZ" id="4C1Obq304NH" role="3uHU7B">
                  <ref role="3cqZAo" to="zn9m:~SystemInfo.isUnix" resolve="isUnix" />
                  <ref role="1PxDUh" to="zn9m:~SystemInfo" resolve="SystemInfo" />
                </node>
                <node concept="3fqX7Q" id="4C1Obq304NI" role="3uHU7w">
                  <node concept="2OqwBi" id="4C1Obq304NJ" role="3fr31v">
                    <node concept="37vLTw" id="2BHiRxghenL" role="2Oq$k0">
                      <ref role="3cqZAo" node="4C1Obq304LV" resolve="scriptFile" />
                    </node>
                    <node concept="liA8E" id="4C1Obq304NL" role="2OqNvi">
                      <ref role="37wK5l" to="guwi:~File.setExecutable(boolean)" resolve="setExecutable" />
                      <node concept="3clFbT" id="4C1Obq304NM" role="37wK5m">
                        <property role="3clFbU" value="true" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs6" id="4C1Obq304NN" role="3cqZAp">
              <node concept="Rm8GO" id="4C1Obq304NO" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="4C1Obq304NP" role="1zxBo5">
            <node concept="XOnhg" id="4C1Obq304NQ" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="xvs04dIfMe" role="1tU5fm">
                <node concept="3uibUv" id="4C1Obq304NR" role="nSUat">
                  <ref role="3uigEE" to="guwi:~IOException" resolve="IOException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="4C1Obq304NS" role="1zc67A">
              <node concept="3clFbJ" id="4JqTvMa_Mg6" role="3cqZAp">
                <node concept="3fqX7Q" id="4JqTvMa_Mg9" role="3clFbw">
                  <node concept="37vLTw" id="4JqTvMa_Mgb" role="3fr31v">
                    <ref role="3cqZAo" node="4C1Obq304LY" resolve="dryRun" />
                  </node>
                </node>
                <node concept="3clFbS" id="4JqTvMa_Mgc" role="3clFbx">
                  <node concept="3clFbF" id="4C1Obq304NT" role="3cqZAp">
                    <node concept="2YIFZM" id="4C1Obq304NU" role="3clFbG">
                      <ref role="37wK5l" to="jkm4:~Messages.showErrorDialog(com.intellij.openapi.project.Project,java.lang.String,java.lang.String)" resolve="showErrorDialog" />
                      <ref role="1Pybhc" to="jkm4:~Messages" resolve="Messages" />
                      <node concept="37vLTw" id="2BHiRxgm6EU" role="37wK5m">
                        <ref role="3cqZAo" node="4C1Obq304O9" resolve="project" />
                      </node>
                      <node concept="3cpWs3" id="4C1Obq304NW" role="37wK5m">
                        <node concept="2OqwBi" id="4C1Obq304NX" role="3uHU7w">
                          <node concept="37vLTw" id="3GM_nagTBoN" role="2Oq$k0">
                            <ref role="3cqZAo" node="4C1Obq304NQ" resolve="e" />
                          </node>
                          <node concept="liA8E" id="4C1Obq304NZ" role="2OqNvi">
                            <ref role="37wK5l" to="wyt6:~Throwable.getMessage()" resolve="getMessage" />
                          </node>
                        </node>
                        <node concept="Xl_RD" id="4C1Obq304O0" role="3uHU7B">
                          <property role="Xl_RC" value="Can't create merger script: " />
                        </node>
                      </node>
                      <node concept="Xl_RD" id="4C1Obq304O1" role="37wK5m">
                        <property role="Xl_RC" value="Can't Create Merger Script" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="4C1Obq304O2" role="3cqZAp">
                <node concept="Rm8GO" id="4C1Obq304O3" role="3cqZAk">
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="4C1Obq304Ok" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="63ZcAL21OIF">
    <property role="TrG5h" value="MergeDriverNotification" />
    <node concept="3Tm1VV" id="63ZcAL21OIG" role="1B3o_S" />
    <node concept="Wx3nA" id="63ZcAL21OJm" role="jymVt">
      <property role="TrG5h" value="SUPPRESSED_PROPERTY_NAME" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="63ZcAL21OJn" role="1B3o_S" />
      <node concept="17QB3L" id="63ZcAL21OJp" role="1tU5fm" />
      <node concept="Xl_RD" id="63ZcAL21OJs" role="33vP2m">
        <property role="Xl_RC" value="merge.driver.suppressed.notification" />
      </node>
    </node>
    <node concept="312cEg" id="63ZcAL21OIS" role="jymVt">
      <property role="TrG5h" value="myProject" />
      <node concept="3Tm6S6" id="63ZcAL21OIT" role="1B3o_S" />
      <node concept="3uibUv" id="63ZcAL21OIV" role="1tU5fm">
        <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
      </node>
    </node>
    <node concept="312cEg" id="6lEzp8ArlVb" role="jymVt">
      <property role="TrG5h" value="myLastNotification" />
      <property role="34CwA1" value="true" />
      <node concept="3Tm6S6" id="6lEzp8ArlVc" role="1B3o_S" />
      <node concept="3uibUv" id="6lEzp8ArlVe" role="1tU5fm">
        <ref role="3uigEE" to="fnpx:~Notification" resolve="Notification" />
      </node>
    </node>
    <node concept="3clFbW" id="63ZcAL21OIH" role="jymVt">
      <node concept="37vLTG" id="63ZcAL21OIP" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="63ZcAL21OIR" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="3cqZAl" id="63ZcAL21OII" role="3clF45" />
      <node concept="3Tm1VV" id="7ZSwRqEVAqp" role="1B3o_S" />
      <node concept="3clFbS" id="63ZcAL21OIK" role="3clF47">
        <node concept="3clFbF" id="63ZcAL21OJ7" role="3cqZAp">
          <node concept="37vLTI" id="63ZcAL21OJ9" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxgmHxh" role="37vLTx">
              <ref role="3cqZAo" node="63ZcAL21OIP" resolve="project" />
            </node>
            <node concept="37vLTw" id="2BHiRxeusHF" role="37vLTJ">
              <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="4Io9bth23Pd" role="jymVt" />
    <node concept="3clFb_" id="3LKVexu7Xl6" role="jymVt">
      <property role="TrG5h" value="calculateCompositeState" />
      <node concept="3uibUv" id="2$dvLMYhqoS" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3Tm6S6" id="3LKVexu7Xla" role="1B3o_S" />
      <node concept="3clFbS" id="3LKVexu7Xl9" role="3clF47">
        <node concept="3cpWs6" id="2$dvLMYhyEL" role="3cqZAp">
          <node concept="2YIFZM" id="3LKVexu7Xlh" role="3cqZAk">
            <ref role="37wK5l" node="3LKVexu7XiU" resolve="getCompositeState" />
            <ref role="1Pybhc" node="3OxOldILH8I" resolve="MergeDriverInstaller" />
            <node concept="37vLTw" id="2BHiRxeukFz" role="37wK5m">
              <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
            </node>
            <node concept="3clFbT" id="3LKVexu7Xlk" role="37wK5m">
              <property role="3clFbU" value="false" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="63ZcAL21OJd" role="jymVt">
      <property role="TrG5h" value="showNotificationIfNeeded" />
      <node concept="3cqZAl" id="63ZcAL21OJe" role="3clF45" />
      <node concept="3Tm1VV" id="63ZcAL21OJf" role="1B3o_S" />
      <node concept="3clFbS" id="63ZcAL21OJg" role="3clF47">
        <node concept="3clFbJ" id="6lEzp8ArlVo" role="3cqZAp">
          <node concept="3clFbS" id="6lEzp8ArlVp" role="3clFbx">
            <node concept="3cpWs6" id="6lEzp8ArmlM" role="3cqZAp" />
          </node>
          <node concept="1Wc70l" id="6lEzp8ArlVC" role="3clFbw">
            <node concept="3fqX7Q" id="6lEzp8ArmlI" role="3uHU7w">
              <node concept="2OqwBi" id="6lEzp8ArmlJ" role="3fr31v">
                <node concept="37vLTw" id="2BHiRxeukDz" role="2Oq$k0">
                  <ref role="3cqZAo" node="6lEzp8ArlVb" resolve="myLastNotification" />
                </node>
                <node concept="liA8E" id="6lEzp8ArmlL" role="2OqNvi">
                  <ref role="37wK5l" to="fnpx:~Notification.isExpired()" resolve="isExpired" />
                </node>
              </node>
            </node>
            <node concept="3y3z36" id="6lEzp8ArlV$" role="3uHU7B">
              <node concept="37vLTw" id="2BHiRxeuL8t" role="3uHU7B">
                <ref role="3cqZAo" node="6lEzp8ArlVb" resolve="myLastNotification" />
              </node>
              <node concept="10Nm6u" id="6lEzp8ArlVB" role="3uHU7w" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="5qoUO7bblLU" role="3cqZAp">
          <node concept="1PaTwC" id="5qoUO7bblLY" role="1aUNEU">
            <node concept="3oM_SD" id="5qoUO7bblM0" role="1PaTwD">
              <property role="3oM_SC" value="Calculating" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM1" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM2" role="1PaTwD">
              <property role="3oM_SC" value="state" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM3" role="1PaTwD">
              <property role="3oM_SC" value="spawns" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM4" role="1PaTwD">
              <property role="3oM_SC" value="external" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM5" role="1PaTwD">
              <property role="3oM_SC" value="VCS" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM6" role="1PaTwD">
              <property role="3oM_SC" value="processes," />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM7" role="1PaTwD">
              <property role="3oM_SC" value="and" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM8" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblM9" role="1PaTwD">
              <property role="3oM_SC" value="VCS" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMa" role="1PaTwD">
              <property role="3oM_SC" value="mapping" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMb" role="1PaTwD">
              <property role="3oM_SC" value="listener" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMc" role="1PaTwD">
              <property role="3oM_SC" value="may" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMd" role="1PaTwD">
              <property role="3oM_SC" value="be" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMe" role="1PaTwD">
              <property role="3oM_SC" value="invoked" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMf" role="1PaTwD">
              <property role="3oM_SC" value="under" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMg" role="1PaTwD">
              <property role="3oM_SC" value="a" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMh" role="1PaTwD">
              <property role="3oM_SC" value="lock" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMi" role="1PaTwD">
              <property role="3oM_SC" value="(e.g." />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMj" role="1PaTwD">
              <property role="3oM_SC" value="inside" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMk" role="1PaTwD">
              <property role="3oM_SC" value="a" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMl" role="1PaTwD">
              <property role="3oM_SC" value="Workspace" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMm" role="1PaTwD">
              <property role="3oM_SC" value="Model" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMn" role="1PaTwD">
              <property role="3oM_SC" value="write" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMo" role="1PaTwD">
              <property role="3oM_SC" value="action," />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMp" role="1PaTwD">
              <property role="3oM_SC" value="MPS-40122)," />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMq" role="1PaTwD">
              <property role="3oM_SC" value="so" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMr" role="1PaTwD">
              <property role="3oM_SC" value="never" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMs" role="1PaTwD">
              <property role="3oM_SC" value="do" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMt" role="1PaTwD">
              <property role="3oM_SC" value="it" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMu" role="1PaTwD">
              <property role="3oM_SC" value="on" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMv" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMw" role="1PaTwD">
              <property role="3oM_SC" value="caller's" />
            </node>
            <node concept="3oM_SD" id="5qoUO7bblMx" role="1PaTwD">
              <property role="3oM_SC" value="thread" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5qoUO7bbh9O" role="3cqZAp">
          <node concept="2OqwBi" id="5qoUO7bbh9Q" role="3clFbG">
            <node concept="2YIFZM" id="5qoUO7bbh9T" role="2Oq$k0">
              <ref role="1Pybhc" to="bd8o:~ApplicationManager" resolve="ApplicationManager" />
              <ref role="37wK5l" to="bd8o:~ApplicationManager.getApplication()" resolve="getApplication" />
            </node>
            <node concept="liA8E" id="5qoUO7bbh9U" role="2OqNvi">
              <ref role="37wK5l" to="bd8o:~Application.executeOnPooledThread(java.lang.Runnable)" resolve="executeOnPooledThread" />
              <node concept="1bVj0M" id="5qoUO7bbh9V" role="37wK5m">
                <node concept="3clFbS" id="5qoUO7bbh9X" role="1bW5cS">
                  <node concept="3clFbJ" id="5qoUO7bbh9Y" role="3cqZAp">
                    <node concept="2OqwBi" id="5qoUO7bbha1" role="3clFbw">
                      <node concept="37vLTw" id="5qoUO7bbha4" role="2Oq$k0">
                        <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
                      </node>
                      <node concept="liA8E" id="5qoUO7bbha5" role="2OqNvi">
                        <ref role="37wK5l" to="1m72:~ComponentManager.isDisposed()" resolve="isDisposed" />
                      </node>
                    </node>
                    <node concept="3clFbS" id="5qoUO7bbha6" role="3clFbx">
                      <node concept="3cpWs6" id="5qoUO7bbha7" role="3cqZAp" />
                    </node>
                  </node>
                  <node concept="3cpWs8" id="2$dvLMYh$Od" role="3cqZAp">
                    <node concept="3cpWsn" id="2$dvLMYh$Og" role="3cpWs9">
                      <property role="TrG5h" value="compositeState" />
                      <property role="2Lvdk3" value="compositeState" />
                      <node concept="3uibUv" id="2$dvLMYh$Oi" role="1tU5fm">
                        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                      </node>
                      <node concept="1rXfSq" id="4hiugqyzbM5" role="33vP2m">
                        <ref role="37wK5l" node="3LKVexu7Xl6" resolve="calculateCompositeState" />
                      </node>
                    </node>
                  </node>
                  <node concept="3clFbJ" id="3LKVexu8mzb" role="3cqZAp">
                    <node concept="22lmx$" id="SERxxVQTsW" role="3clFbw">
                      <node concept="3clFbC" id="SERxxVR16U" role="3uHU7B">
                        <node concept="Rm8GO" id="SERxxVRb9j" role="3uHU7w">
                          <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                          <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                        </node>
                        <node concept="37vLTw" id="SERxxVQX3I" role="3uHU7B">
                          <ref role="3cqZAo" node="2$dvLMYh$Og" resolve="compositeState" />
                        </node>
                      </node>
                      <node concept="3clFbC" id="3LKVexu8mzf" role="3uHU7w">
                        <node concept="Rm8GO" id="3LKVexu8mzj" role="3uHU7w">
                          <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                          <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                        </node>
                        <node concept="37vLTw" id="2BHiRxeurqh" role="3uHU7B">
                          <ref role="3cqZAo" node="2$dvLMYh$Og" resolve="compositeState" />
                        </node>
                      </node>
                    </node>
                    <node concept="3clFbS" id="3LKVexu8mzd" role="3clFbx">
                      <node concept="3cpWs6" id="3LKVexu8mzk" role="3cqZAp" />
                    </node>
                  </node>
                  <node concept="3clFbF" id="63ZcAL228Ss" role="3cqZAp">
                    <node concept="1rXfSq" id="4hiugqyyYfI" role="3clFbG">
                      <ref role="37wK5l" node="63ZcAL228Sm" resolve="showNotifications" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="63ZcAL228Sm" role="jymVt">
      <property role="TrG5h" value="showNotifications" />
      <property role="od$2w" value="true" />
      <node concept="3cqZAl" id="63ZcAL228Sn" role="3clF45" />
      <node concept="3Tm6S6" id="63ZcAL228Sq" role="1B3o_S" />
      <node concept="3clFbS" id="63ZcAL228Sp" role="3clF47">
        <node concept="3SKdUt" id="7ZSwRqEYwQh" role="3cqZAp">
          <node concept="1PaTwC" id="7ZSwRqEYwQl" role="1aUNEU">
            <node concept="3oM_SD" id="7ZSwRqEYwQn" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQo" role="1PaTwD">
              <property role="3oM_SC" value="startup" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQp" role="1PaTwD">
              <property role="3oM_SC" value="activity" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQq" role="1PaTwD">
              <property role="3oM_SC" value="and" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQr" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQs" role="1PaTwD">
              <property role="3oM_SC" value="VCS" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQt" role="1PaTwD">
              <property role="3oM_SC" value="mapping" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQu" role="1PaTwD">
              <property role="3oM_SC" value="listener" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQv" role="1PaTwD">
              <property role="3oM_SC" value="may" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQw" role="1PaTwD">
              <property role="3oM_SC" value="race" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQx" role="1PaTwD">
              <property role="3oM_SC" value="here," />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQy" role="1PaTwD">
              <property role="3oM_SC" value="hence" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQz" role="1PaTwD">
              <property role="3oM_SC" value="the" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQ$" role="1PaTwD">
              <property role="3oM_SC" value="repeated" />
            </node>
            <node concept="3oM_SD" id="7ZSwRqEYwQ_" role="1PaTwD">
              <property role="3oM_SC" value="check" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="7ZSwRqEW5R0" role="3cqZAp">
          <node concept="3clFbS" id="7ZSwRqEW5R1" role="3clFbx">
            <node concept="3cpWs6" id="7ZSwRqEW5R2" role="3cqZAp" />
          </node>
          <node concept="1Wc70l" id="7ZSwRqEW5R3" role="3clFbw">
            <node concept="3fqX7Q" id="7ZSwRqEW5R4" role="3uHU7w">
              <node concept="2OqwBi" id="7ZSwRqEW5R5" role="3fr31v">
                <node concept="37vLTw" id="7ZSwRqEW5R6" role="2Oq$k0">
                  <ref role="3cqZAo" node="6lEzp8ArlVb" resolve="myLastNotification" />
                </node>
                <node concept="liA8E" id="7ZSwRqEW5R7" role="2OqNvi">
                  <ref role="37wK5l" to="fnpx:~Notification.isExpired()" resolve="isExpired" />
                </node>
              </node>
            </node>
            <node concept="3y3z36" id="7ZSwRqEW5R8" role="3uHU7B">
              <node concept="37vLTw" id="7ZSwRqEW5R9" role="3uHU7B">
                <ref role="3cqZAo" node="6lEzp8ArlVb" resolve="myLastNotification" />
              </node>
              <node concept="10Nm6u" id="7ZSwRqEW5Ra" role="3uHU7w" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="127cgHIfgPA" role="3cqZAp">
          <node concept="3cpWsn" id="127cgHIfgPB" role="3cpWs9">
            <property role="TrG5h" value="vcsNames" />
            <node concept="2hMVRd" id="127cgHIfgPC" role="1tU5fm">
              <node concept="17QB3L" id="127cgHIfgPD" role="2hN53Y" />
            </node>
            <node concept="2ShNRf" id="127cgHIfgPE" role="33vP2m">
              <node concept="2i4dXS" id="127cgHIfgPF" role="2ShVmc">
                <node concept="17QB3L" id="127cgHIfgPG" role="HW$YZ" />
                <node concept="2OqwBi" id="3TyyBB_fKKU" role="I$8f6">
                  <node concept="2OqwBi" id="127cgHIfgPH" role="2Oq$k0">
                    <node concept="1eOMI4" id="127cgHIfgPI" role="2Oq$k0">
                      <node concept="10QFUN" id="127cgHIfgPJ" role="1eOMHV">
                        <node concept="2OqwBi" id="127cgHIfgPK" role="10QFUP">
                          <node concept="2YIFZM" id="127cgHIfgPL" role="2Oq$k0">
                            <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getInstance(com.intellij.openapi.project.Project)" resolve="getInstance" />
                            <ref role="1Pybhc" to="jlcv:~ProjectLevelVcsManager" resolve="ProjectLevelVcsManager" />
                            <node concept="37vLTw" id="2BHiRxeuHr1" role="37wK5m">
                              <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
                            </node>
                          </node>
                          <node concept="liA8E" id="127cgHIfgPN" role="2OqNvi">
                            <ref role="37wK5l" to="jlcv:~ProjectLevelVcsManager.getDirectoryMappings()" resolve="getDirectoryMappings" />
                          </node>
                        </node>
                        <node concept="_YKpA" id="127cgHIfgPO" role="10QFUM">
                          <node concept="3uibUv" id="127cgHIfgPP" role="_ZDj9">
                            <ref role="3uigEE" to="jlcv:~VcsDirectoryMapping" resolve="VcsDirectoryMapping" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="3$u5V9" id="127cgHIfgPQ" role="2OqNvi">
                      <node concept="1bVj0M" id="127cgHIfgPR" role="23t8la">
                        <node concept="3clFbS" id="127cgHIfgPS" role="1bW5cS">
                          <node concept="3clFbF" id="127cgHIfgPT" role="3cqZAp">
                            <node concept="2OqwBi" id="127cgHIfgPU" role="3clFbG">
                              <node concept="37vLTw" id="2BHiRxgm6FN" role="2Oq$k0">
                                <ref role="3cqZAo" node="5W7E4fV0XTq" resolve="dm" />
                              </node>
                              <node concept="liA8E" id="127cgHIfgPW" role="2OqNvi">
                                <ref role="37wK5l" to="jlcv:~VcsDirectoryMapping.getVcs()" resolve="getVcs" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="gl6BB" id="5W7E4fV0XTq" role="1bW2Oz">
                          <property role="TrG5h" value="dm" />
                          <node concept="2jxLKc" id="5W7E4fV0XTr" role="1tU5fm" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="3zZkjj" id="3TyyBB_fKKB" role="2OqNvi">
                    <node concept="1bVj0M" id="3TyyBB_fKKC" role="23t8la">
                      <node concept="3clFbS" id="3TyyBB_fKKD" role="1bW5cS">
                        <node concept="3clFbF" id="3TyyBB_fKKG" role="3cqZAp">
                          <node concept="2OqwBi" id="3TyyBB_fKKO" role="3clFbG">
                            <node concept="37vLTw" id="2BHiRxgmJgZ" role="2Oq$k0">
                              <ref role="3cqZAo" node="5W7E4fV0XTs" resolve="vn" />
                            </node>
                            <node concept="17RvpY" id="3TyyBB_fKKS" role="2OqNvi" />
                          </node>
                        </node>
                      </node>
                      <node concept="gl6BB" id="5W7E4fV0XTs" role="1bW2Oz">
                        <property role="TrG5h" value="vn" />
                        <node concept="2jxLKc" id="5W7E4fV0XTt" role="1tU5fm" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="63ZcAL22cko" role="3cqZAp">
          <node concept="3cpWsn" id="63ZcAL22ckp" role="3cpWs9">
            <property role="TrG5h" value="whichVcses" />
            <node concept="17QB3L" id="63ZcAL22ckq" role="1tU5fm" />
            <node concept="2OqwBi" id="7Etb25iy8Lk" role="33vP2m">
              <node concept="2OqwBi" id="63ZcAL22ctA" role="2Oq$k0">
                <node concept="37vLTw" id="3GM_nagTsVC" role="2Oq$k0">
                  <ref role="3cqZAo" node="127cgHIfgPB" resolve="vcsNames" />
                </node>
                <node concept="3$u5V9" id="127cgHIfgQ0" role="2OqNvi">
                  <node concept="1bVj0M" id="127cgHIfgQ1" role="23t8la">
                    <node concept="3clFbS" id="127cgHIfgQ2" role="1bW5cS">
                      <node concept="3clFbF" id="127cgHIfgZ$" role="3cqZAp">
                        <node concept="2OqwBi" id="127cgHIfgZI" role="3clFbG">
                          <node concept="2OqwBi" id="127cgHIfgZC" role="2Oq$k0">
                            <node concept="2YIFZM" id="127cgHIfgZA" role="2Oq$k0">
                              <ref role="37wK5l" to="qv1t:~AllVcses.getInstance(com.intellij.openapi.project.Project)" resolve="getInstance" />
                              <ref role="1Pybhc" to="qv1t:~AllVcses" resolve="AllVcses" />
                              <node concept="37vLTw" id="2BHiRxeuW13" role="37wK5m">
                                <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
                              </node>
                            </node>
                            <node concept="liA8E" id="127cgHIfgZG" role="2OqNvi">
                              <ref role="37wK5l" to="qv1t:~AllVcsesI.getByName(java.lang.String)" resolve="getByName" />
                              <node concept="37vLTw" id="2BHiRxghfnS" role="37wK5m">
                                <ref role="3cqZAo" node="5W7E4fV0XTu" resolve="vn" />
                              </node>
                            </node>
                          </node>
                          <node concept="liA8E" id="127cgHIfiJ9" role="2OqNvi">
                            <ref role="37wK5l" to="jlcv:~AbstractVcs.getDisplayName()" resolve="getDisplayName" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="gl6BB" id="5W7E4fV0XTu" role="1bW2Oz">
                      <property role="TrG5h" value="vn" />
                      <node concept="2jxLKc" id="5W7E4fV0XTv" role="1tU5fm" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3uJxvA" id="7Etb25iy8Lw" role="2OqNvi">
                <node concept="Xl_RD" id="7Etb25iyd_h" role="3uJOhx">
                  <property role="Xl_RC" value="and" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="63ZcAL22ctF" role="3cqZAp">
          <node concept="3cpWsn" id="63ZcAL22ctG" role="3cpWs9">
            <property role="TrG5h" value="message" />
            <node concept="17QB3L" id="63ZcAL22ctM" role="1tU5fm" />
            <node concept="3cpWs3" id="3fU80iE1zWk" role="33vP2m">
              <node concept="Xl_RD" id="3fU80iE1xd8" role="3uHU7w">
                <property role="Xl_RC" value="&gt;More info&lt;/a&gt;).&lt;p&gt;&lt;a href=\&quot;install\&quot;&gt;Update&lt;/a&gt;&lt;/p&gt;" />
              </node>
              <node concept="3cpWs3" id="14CscpcLAjN" role="3uHU7B">
                <node concept="3cpWs3" id="14CscpcLA7y" role="3uHU7B">
                  <node concept="Xl_RD" id="14CscpcLA7C" role="3uHU7B">
                    <property role="Xl_RC" value="&lt;p&gt;This project uses " />
                  </node>
                  <node concept="37vLTw" id="14CscpcLATB" role="3uHU7w">
                    <ref role="3cqZAo" node="63ZcAL22ckp" resolve="whichVcses" />
                  </node>
                </node>
                <node concept="Xl_RD" id="14CscpcLAjV" role="3uHU7w">
                  <property role="Xl_RC" value=". For better integration with MPS, it is necessary to update VCS settings (&lt;a href=\&quot;https://www.jetbrains.com/help/mps/version-control-integration.html#vcsadd-ons\&quot;" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="6lEzp8ArlVg" role="3cqZAp">
          <node concept="37vLTI" id="6lEzp8ArlVi" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuxJ9" role="37vLTJ">
              <ref role="3cqZAo" node="6lEzp8ArlVb" resolve="myLastNotification" />
            </node>
            <node concept="2ShNRf" id="63ZcAL22bYE" role="37vLTx">
              <node concept="1pGfFk" id="63ZcAL22bYG" role="2ShVmc">
                <ref role="37wK5l" to="fnpx:~Notification.&lt;init&gt;(java.lang.String,java.lang.String,java.lang.String,com.intellij.notification.NotificationType,com.intellij.notification.NotificationListener)" resolve="Notification" />
                <node concept="Xl_RD" id="63ZcAL22bYK" role="37wK5m">
                  <property role="Xl_RC" value="MergeDriver" />
                </node>
                <node concept="Xl_RD" id="63ZcAL22bYM" role="37wK5m">
                  <property role="Xl_RC" value="VCS Addons" />
                </node>
                <node concept="37vLTw" id="3GM_nagTw14" role="37wK5m">
                  <ref role="3cqZAo" node="63ZcAL22ctG" resolve="message" />
                </node>
                <node concept="Rm8GO" id="63ZcAL22bYR" role="37wK5m">
                  <ref role="1Px2BO" to="fnpx:~NotificationType" resolve="NotificationType" />
                  <ref role="Rm8GQ" to="fnpx:~NotificationType.WARNING" resolve="WARNING" />
                </node>
                <node concept="2ShNRf" id="63ZcAL22ciL" role="37wK5m">
                  <node concept="YeOm9" id="63ZcAL22ciN" role="2ShVmc">
                    <node concept="1Y3b0j" id="63ZcAL22ciO" role="YeSDq">
                      <property role="2bfB8j" value="true" />
                      <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                      <ref role="1Y3XeK" to="fnpx:~NotificationListener" resolve="NotificationListener" />
                      <node concept="3Tm1VV" id="63ZcAL22ciP" role="1B3o_S" />
                      <node concept="3clFb_" id="63ZcAL22ciQ" role="jymVt">
                        <property role="1EzhhJ" value="false" />
                        <property role="TrG5h" value="hyperlinkUpdate" />
                        <property role="DiZV1" value="false" />
                        <node concept="3Tm1VV" id="63ZcAL22ciR" role="1B3o_S" />
                        <node concept="3cqZAl" id="63ZcAL22ciS" role="3clF45" />
                        <node concept="37vLTG" id="63ZcAL22ciT" role="3clF46">
                          <property role="TrG5h" value="notification" />
                          <node concept="3uibUv" id="63ZcAL22ciU" role="1tU5fm">
                            <ref role="3uigEE" to="fnpx:~Notification" resolve="Notification" />
                          </node>
                          <node concept="2AHcQZ" id="63ZcAL22ciV" role="2AJF6D">
                            <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                          </node>
                        </node>
                        <node concept="37vLTG" id="63ZcAL22ciW" role="3clF46">
                          <property role="TrG5h" value="e" />
                          <node concept="3uibUv" id="63ZcAL22ciX" role="1tU5fm">
                            <ref role="3uigEE" to="gsia:~HyperlinkEvent" resolve="HyperlinkEvent" />
                          </node>
                          <node concept="2AHcQZ" id="63ZcAL22ciY" role="2AJF6D">
                            <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                          </node>
                        </node>
                        <node concept="3clFbS" id="63ZcAL22ciZ" role="3clF47">
                          <node concept="3clFbJ" id="3riZMBy7lgv" role="3cqZAp">
                            <node concept="3clFbS" id="3riZMBy7lgw" role="3clFbx">
                              <node concept="3cpWs6" id="3riZMBy7JNx" role="3cqZAp" />
                            </node>
                            <node concept="3y3z36" id="3riZMBy7lgD" role="3clFbw">
                              <node concept="2OqwBi" id="3riZMBy7lg$" role="3uHU7B">
                                <node concept="37vLTw" id="2BHiRxgm7cL" role="2Oq$k0">
                                  <ref role="3cqZAo" node="63ZcAL22ciW" resolve="e" />
                                </node>
                                <node concept="liA8E" id="3riZMBy7lgC" role="2OqNvi">
                                  <ref role="37wK5l" to="gsia:~HyperlinkEvent.getEventType()" resolve="getEventType" />
                                </node>
                              </node>
                              <node concept="10M0yZ" id="3riZMBy7JNw" role="3uHU7w">
                                <ref role="1PxDUh" to="gsia:~HyperlinkEvent$EventType" resolve="HyperlinkEvent.EventType" />
                                <ref role="3cqZAo" to="gsia:~HyperlinkEvent$EventType.ACTIVATED" resolve="ACTIVATED" />
                              </node>
                            </node>
                          </node>
                          <node concept="3clFbJ" id="4kwL$UZHXoU" role="3cqZAp">
                            <node concept="3clFbS" id="4kwL$UZHXoV" role="3clFbx">
                              <node concept="3clFbF" id="6KGokXnActr" role="3cqZAp">
                                <node concept="2YIFZM" id="6KGokXnActt" role="3clFbG">
                                  <ref role="37wK5l" to="ddhc:~BrowserUtil.launchBrowser(java.lang.String)" resolve="launchBrowser" />
                                  <ref role="1Pybhc" to="ddhc:~BrowserUtil" resolve="BrowserUtil" />
                                  <node concept="2OqwBi" id="6KGokXnAct_" role="37wK5m">
                                    <node concept="2OqwBi" id="6KGokXnActv" role="2Oq$k0">
                                      <node concept="37vLTw" id="2BHiRxghfx6" role="2Oq$k0">
                                        <ref role="3cqZAo" node="63ZcAL22ciW" resolve="e" />
                                      </node>
                                      <node concept="liA8E" id="6KGokXnActz" role="2OqNvi">
                                        <ref role="37wK5l" to="gsia:~HyperlinkEvent.getURL()" resolve="getURL" />
                                      </node>
                                    </node>
                                    <node concept="liA8E" id="6KGokXnActD" role="2OqNvi">
                                      <ref role="37wK5l" to="zf81:~URL.toExternalForm()" resolve="toExternalForm" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="3cpWs6" id="6KGokXnAkd$" role="3cqZAp" />
                            </node>
                            <node concept="3clFbJ" id="4kwL$UZHXp1" role="9aQIa">
                              <node concept="3clFbS" id="4kwL$UZHXp2" role="3clFbx">
                                <node concept="3clFbF" id="4kwL$UZHXp3" role="3cqZAp">
                                  <node concept="2YIFZM" id="4kwL$UZHXp4" role="3clFbG">
                                    <ref role="1Pybhc" node="3OxOldILH8I" resolve="MergeDriverInstaller" />
                                    <ref role="37wK5l" node="3OxOldILLP6" resolve="installWhereNeeded" />
                                    <node concept="37vLTw" id="2BHiRxeuh$m" role="37wK5m">
                                      <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="9aQIb" id="4kwL$UZHXph" role="9aQIa">
                                <node concept="3clFbS" id="4kwL$UZHXpi" role="9aQI4">
                                  <node concept="1gVbGN" id="4kwL$UZHXpj" role="3cqZAp">
                                    <node concept="3clFbT" id="4kwL$UZHXpk" role="1gVkn0">
                                      <property role="3clFbU" value="false" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                              <node concept="2OqwBi" id="4kwL$UZHXpl" role="3clFbw">
                                <node concept="Xl_RD" id="4kwL$UZHXpm" role="2Oq$k0">
                                  <property role="Xl_RC" value="install" />
                                </node>
                                <node concept="liA8E" id="4kwL$UZHXpn" role="2OqNvi">
                                  <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                                  <node concept="2OqwBi" id="4kwL$UZHXpo" role="37wK5m">
                                    <node concept="37vLTw" id="2BHiRxgkWz1" role="2Oq$k0">
                                      <ref role="3cqZAo" node="63ZcAL22ciW" resolve="e" />
                                    </node>
                                    <node concept="liA8E" id="4kwL$UZHXpq" role="2OqNvi">
                                      <ref role="37wK5l" to="gsia:~HyperlinkEvent.getDescription()" resolve="getDescription" />
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                            <node concept="3y3z36" id="4kwL$UZHZ0N" role="3clFbw">
                              <node concept="10Nm6u" id="4kwL$UZHZ0Q" role="3uHU7w" />
                              <node concept="2OqwBi" id="4kwL$UZHXpx" role="3uHU7B">
                                <node concept="37vLTw" id="2BHiRxgha7H" role="2Oq$k0">
                                  <ref role="3cqZAo" node="63ZcAL22ciW" resolve="e" />
                                </node>
                                <node concept="liA8E" id="4kwL$UZHXp_" role="2OqNvi">
                                  <ref role="37wK5l" to="gsia:~HyperlinkEvent.getURL()" resolve="getURL" />
                                </node>
                              </node>
                            </node>
                          </node>
                          <node concept="3clFbF" id="63ZcAL22ctZ" role="3cqZAp">
                            <node concept="2OqwBi" id="63ZcAL22cu1" role="3clFbG">
                              <node concept="37vLTw" id="2BHiRxghgdq" role="2Oq$k0">
                                <ref role="3cqZAo" node="63ZcAL22ciT" resolve="notification" />
                              </node>
                              <node concept="liA8E" id="63ZcAL22cu5" role="2OqNvi">
                                <ref role="37wK5l" to="fnpx:~Notification.expire()" resolve="expire" />
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="2AHcQZ" id="3tYsUK_Uv_K" role="2AJF6D">
                          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="63ZcAL22bUT" role="3cqZAp">
          <node concept="2YIFZM" id="63ZcAL22bUV" role="3clFbG">
            <ref role="37wK5l" to="3a50:~ThreadUtils.runInUIThreadNoWait(java.lang.Runnable)" resolve="runInUIThreadNoWait" />
            <ref role="1Pybhc" to="3a50:~ThreadUtils" resolve="ThreadUtils" />
            <node concept="1bVj0M" id="63ZcAL22bUW" role="37wK5m">
              <node concept="3clFbS" id="63ZcAL22bUX" role="1bW5cS">
                <node concept="3clFbJ" id="1LArolxZL8a" role="3cqZAp">
                  <node concept="3clFbS" id="1LArolxZL8c" role="3clFbx">
                    <node concept="3cpWs6" id="1LArolxZOrS" role="3cqZAp" />
                  </node>
                  <node concept="2OqwBi" id="1LArolxZN1L" role="3clFbw">
                    <node concept="37vLTw" id="1LArolxZM2K" role="2Oq$k0">
                      <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
                    </node>
                    <node concept="liA8E" id="1LArolxZNGq" role="2OqNvi">
                      <ref role="37wK5l" to="1m72:~ComponentManager.isDisposed()" resolve="isDisposed" />
                    </node>
                  </node>
                </node>
                <node concept="3clFbF" id="63ZcAL22bY_" role="3cqZAp">
                  <node concept="2YIFZM" id="63ZcAL22bYD" role="3clFbG">
                    <ref role="1Pybhc" to="fnpx:~Notifications$Bus" resolve="Notifications.Bus" />
                    <ref role="37wK5l" to="fnpx:~Notifications$Bus.notify(com.intellij.notification.Notification,com.intellij.openapi.project.Project)" resolve="notify" />
                    <node concept="37vLTw" id="2BHiRxeuMzC" role="37wK5m">
                      <ref role="3cqZAo" node="6lEzp8ArlVb" resolve="myLastNotification" />
                    </node>
                    <node concept="37vLTw" id="2BHiRxeufPe" role="37wK5m">
                      <ref role="3cqZAo" node="63ZcAL21OIS" resolve="myProject" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="2YIFZL" id="63ZcAL21OIW" role="jymVt">
      <property role="TrG5h" value="getInstance" />
      <node concept="3uibUv" id="ZbBldQnjZn" role="3clF45">
        <ref role="3uigEE" node="63ZcAL21OIF" resolve="MergeDriverNotification" />
      </node>
      <node concept="3Tm1VV" id="63ZcAL21OIY" role="1B3o_S" />
      <node concept="3clFbS" id="63ZcAL21OIZ" role="3clF47">
        <node concept="3cpWs6" id="7ZSwRqEYujG" role="3cqZAp">
          <node concept="2OqwBi" id="7ZSwRqEYvaa" role="3cqZAk">
            <node concept="37vLTw" id="7ZSwRqEYujM" role="2Oq$k0">
              <ref role="3cqZAo" node="63ZcAL21OJ0" resolve="project" />
            </node>
            <node concept="liA8E" id="7ZSwRqEYvab" role="2OqNvi">
              <ref role="37wK5l" to="1m72:~ComponentManager.getService(java.lang.Class)" resolve="getService" />
              <node concept="3VsKOn" id="7ZSwRqEYvac" role="37wK5m">
                <ref role="3VsUkX" node="63ZcAL21OIF" resolve="MergeDriverNotification" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="63ZcAL21OJ0" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="63ZcAL21OJ1" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="5HR7KzqmxlV">
    <property role="TrG5h" value="GitGlobalConfigFixesInstaller" />
    <property role="3GE5qa" value="installers" />
    <node concept="3uibUv" id="5HR7Kzqmxrz" role="1zkMxy">
      <ref role="3uigEE" node="1crbmp8Of6i" resolve="AbstractInstaller" />
    </node>
    <node concept="3clFbW" id="5HR7KzqmxlW" role="jymVt">
      <node concept="37vLTG" id="5HR7KzqmxlX" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="5HR7KzqmxlY" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="3cqZAl" id="5HR7KzqmxlZ" role="3clF45" />
      <node concept="3Tm1VV" id="5HR7Kzqmxm0" role="1B3o_S" />
      <node concept="3clFbS" id="5HR7Kzqmxm1" role="3clF47">
        <node concept="XkiVB" id="5HR7Kzqmxm2" role="3cqZAp">
          <ref role="37wK5l" node="1crbmp8Of6J" resolve="AbstractInstaller" />
          <node concept="37vLTw" id="2BHiRxgheFN" role="37wK5m">
            <ref role="3cqZAo" node="5HR7KzqmxlX" resolve="project" />
          </node>
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="5HR7Kzqmxmo" role="jymVt">
      <property role="TrG5h" value="install" />
      <node concept="37vLTG" id="5HR7Kzqmxmp" role="3clF46">
        <property role="TrG5h" value="dryRun" />
        <node concept="10P_77" id="5HR7Kzqmxmq" role="1tU5fm" />
      </node>
      <node concept="3uibUv" id="5HR7Kzqmxmr" role="3clF45">
        <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
      </node>
      <node concept="3clFbS" id="5HR7Kzqmxms" role="3clF47">
        <node concept="3clFbJ" id="6huC_SJuiRC" role="3cqZAp">
          <node concept="3clFbS" id="6huC_SJuiRD" role="3clFbx">
            <node concept="3cpWs6" id="6huC_SJuiRE" role="3cqZAp">
              <node concept="Rm8GO" id="SERxxVLGiZ" role="3cqZAk">
                <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3fqX7Q" id="6v$pYWLqGHK" role="3clFbw">
            <node concept="2YIFZM" id="6v$pYWLqGHJ" role="3fr31v">
              <ref role="37wK5l" to="4rb9:60S3DtlPd$R" resolve="isGitPluginEnabled" />
              <ref role="1Pybhc" to="4rb9:60S3DtlPd$o" resolve="PluginUtil" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="4Row1kx$GwM" role="3cqZAp">
          <node concept="1PaTwC" id="4Row1kx$GwN" role="1aUNEU">
            <node concept="3oM_SD" id="4Row1kx$H1t" role="1PaTwD">
              <property role="3oM_SC" value="check" />
            </node>
            <node concept="3oM_SD" id="4Row1kx$H1v" role="1PaTwD">
              <property role="3oM_SC" value="for" />
            </node>
            <node concept="3oM_SD" id="4Row1kx$H1y" role="1PaTwD">
              <property role="3oM_SC" value="default" />
            </node>
            <node concept="3oM_SD" id="4Row1kx$H1A" role="1PaTwD">
              <property role="3oM_SC" value="project" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="4Row1kx$Hq0" role="3cqZAp">
          <node concept="3clFbS" id="4Row1kx$Hq2" role="3clFbx">
            <node concept="3cpWs6" id="4Row1kx$KSS" role="3cqZAp">
              <node concept="Rm8GO" id="4Row1kx$KST" role="3cqZAk">
                <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3clFbC" id="4Row1kx$Kd1" role="3clFbw">
            <node concept="10Nm6u" id="4Row1kx$KFj" role="3uHU7w" />
            <node concept="2OqwBi" id="4Row1kx$IVl" role="3uHU7B">
              <node concept="37vLTw" id="4Row1kx$I7q" role="2Oq$k0">
                <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
              </node>
              <node concept="liA8E" id="4Row1kx$JFT" role="2OqNvi">
                <ref role="37wK5l" to="4nm9:~Project.getBaseDir()" resolve="getBaseDir" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3J1_TO" id="71_7HOKW74H" role="3cqZAp">
          <node concept="3clFbS" id="71_7HOKW74I" role="1zxBo7">
            <node concept="3cpWs8" id="71_7HOKW74v" role="3cqZAp">
              <node concept="3cpWsn" id="71_7HOKW74w" role="3cpWs9">
                <property role="TrG5h" value="currentValue" />
                <node concept="17QB3L" id="71_7HOKW74D" role="1tU5fm" />
                <node concept="2YIFZM" id="71_7HOKW74y" role="33vP2m">
                  <ref role="1Pybhc" node="5NwFio4S_lA" resolve="GitConfigUtilWrapped" />
                  <ref role="37wK5l" node="5NwFio4S_C3" resolve="getValue" />
                  <node concept="37vLTw" id="2BHiRxeuL7k" role="37wK5m">
                    <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                  </node>
                  <node concept="2OqwBi" id="71_7HOKW74$" role="37wK5m">
                    <node concept="37vLTw" id="2BHiRxeumLC" role="2Oq$k0">
                      <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                    </node>
                    <node concept="liA8E" id="71_7HOKW74A" role="2OqNvi">
                      <ref role="37wK5l" to="4nm9:~Project.getBaseDir()" resolve="getBaseDir" />
                    </node>
                  </node>
                  <node concept="10M0yZ" id="4wxeloVyF7B" role="37wK5m">
                    <ref role="3cqZAo" to="dtmf:~GitConfigUtil.CORE_AUTOCRLF" resolve="CORE_AUTOCRLF" />
                    <ref role="1PxDUh" to="dtmf:~GitConfigUtil" resolve="GitConfigUtil" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="71_7HOKW6Td" role="3cqZAp">
              <node concept="3clFbS" id="71_7HOKW6Tf" role="3clFbx">
                <node concept="3cpWs6" id="71_7HOKW75p" role="3cqZAp">
                  <node concept="Rm8GO" id="71_7HOKW75d" role="3cqZAk">
                    <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  </node>
                </node>
              </node>
              <node concept="2OqwBi" id="71_7HOKW74q" role="3clFbw">
                <node concept="liA8E" id="71_7HOKW74u" role="2OqNvi">
                  <ref role="37wK5l" to="wyt6:~String.equals(java.lang.Object)" resolve="equals" />
                  <node concept="37vLTw" id="3GM_nagT_EF" role="37wK5m">
                    <ref role="3cqZAo" node="71_7HOKW74w" resolve="currentValue" />
                  </node>
                </node>
                <node concept="10M0yZ" id="SqGzJ0Gdnf" role="2Oq$k0">
                  <ref role="1PxDUh" to="wbby:~GitCrlfUtil" resolve="GitCrlfUtil" />
                  <ref role="3cqZAo" to="wbby:~GitCrlfUtil.RECOMMENDED_VALUE" resolve="RECOMMENDED_VALUE" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="71_7HOKW74J" role="1zxBo5">
            <node concept="XOnhg" id="71_7HOKW74K" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="xvs04dIfMg" role="1tU5fm">
                <node concept="3uibUv" id="71_7HOKW74N" role="nSUat">
                  <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="71_7HOKW74M" role="1zc67A">
              <node concept="3clFbJ" id="71_7HOKW74Z" role="3cqZAp">
                <node concept="3clFbS" id="71_7HOKW750" role="3clFbx">
                  <node concept="RRSsy" id="3jYQuSB36Nt" role="3cqZAp">
                    <property role="RRSoG" value="gZ5fksE/warn" />
                    <node concept="Xl_RD" id="71_7HOKW757" role="RRSoy">
                      <property role="Xl_RC" value="Can't get value" />
                    </node>
                    <node concept="37vLTw" id="3GM_nagTuu_" role="RRSow">
                      <ref role="3cqZAo" node="71_7HOKW74K" resolve="e" />
                    </node>
                  </node>
                </node>
                <node concept="3fqX7Q" id="71_7HOKW753" role="3clFbw">
                  <node concept="37vLTw" id="2BHiRxglaYd" role="3fr31v">
                    <ref role="3cqZAo" node="5HR7Kzqmxmp" resolve="dryRun" />
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="71_7HOKW74O" role="3cqZAp">
                <node concept="Rm8GO" id="71_7HOKW75a" role="3cqZAk">
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="71_7HOKWg9l" role="3cqZAp" />
        <node concept="3clFbJ" id="71_7HOKW75q" role="3cqZAp">
          <node concept="3clFbS" id="71_7HOKW75r" role="3clFbx">
            <node concept="3cpWs6" id="71_7HOKW75v" role="3cqZAp">
              <node concept="Rm8GO" id="71_7HOKW75y" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="37vLTw" id="2BHiRxgm5JB" role="3clFbw">
            <ref role="3cqZAo" node="5HR7Kzqmxmp" resolve="dryRun" />
          </node>
        </node>
        <node concept="3clFbH" id="71_7HOKWg9m" role="3cqZAp" />
        <node concept="3J1_TO" id="71_7HOKW75_" role="3cqZAp">
          <node concept="3clFbS" id="71_7HOKW75A" role="1zxBo7">
            <node concept="3clFbF" id="SqGzJ0FZiH" role="3cqZAp">
              <node concept="2YIFZM" id="SqGzJ0FZxY" role="3clFbG">
                <ref role="1Pybhc" node="5NwFio4S_lA" resolve="GitConfigUtilWrapped" />
                <ref role="37wK5l" node="5NwFio4S_DI" resolve="setValue" />
                <node concept="37vLTw" id="SqGzJ0FZGg" role="37wK5m">
                  <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                </node>
                <node concept="2OqwBi" id="SqGzJ0Gaxo" role="37wK5m">
                  <node concept="37vLTw" id="SqGzJ0Gae6" role="2Oq$k0">
                    <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                  </node>
                  <node concept="liA8E" id="SqGzJ0GaNX" role="2OqNvi">
                    <ref role="37wK5l" to="4nm9:~Project.getBaseDir()" resolve="getBaseDir" />
                  </node>
                </node>
                <node concept="10M0yZ" id="SqGzJ0GbeG" role="37wK5m">
                  <ref role="1PxDUh" to="dtmf:~GitConfigUtil" resolve="GitConfigUtil" />
                  <ref role="3cqZAo" to="dtmf:~GitConfigUtil.CORE_AUTOCRLF" resolve="CORE_AUTOCRLF" />
                </node>
                <node concept="10M0yZ" id="SqGzJ0GclU" role="37wK5m">
                  <ref role="1PxDUh" to="wbby:~GitCrlfUtil" resolve="GitCrlfUtil" />
                  <ref role="3cqZAo" to="wbby:~GitCrlfUtil.RECOMMENDED_VALUE" resolve="RECOMMENDED_VALUE" />
                </node>
                <node concept="Xl_RD" id="SqGzJ0Gbte" role="37wK5m">
                  <property role="Xl_RC" value="--global" />
                </node>
              </node>
            </node>
            <node concept="3cpWs6" id="71_7HOKWcOu" role="3cqZAp">
              <node concept="Rm8GO" id="71_7HOKWcOx" role="3cqZAk">
                <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              </node>
            </node>
          </node>
          <node concept="3uVAMA" id="71_7HOKW75J" role="1zxBo5">
            <node concept="XOnhg" id="71_7HOKW75K" role="1zc67B">
              <property role="3TUv4t" value="false" />
              <property role="TrG5h" value="e" />
              <node concept="nSUau" id="xvs04dIfMi" role="1tU5fm">
                <node concept="3uibUv" id="71_7HOKW75L" role="nSUat">
                  <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                </node>
              </node>
            </node>
            <node concept="3clFbS" id="71_7HOKW75M" role="1zc67A">
              <node concept="RRSsy" id="3jYQuSB36N_" role="3cqZAp">
                <property role="RRSoG" value="gZ5fksE/warn" />
                <node concept="Xl_RD" id="71_7HOKW75Q" role="RRSoy">
                  <property role="Xl_RC" value="Can't set value" />
                </node>
                <node concept="37vLTw" id="3GM_nagTAJn" role="RRSow">
                  <ref role="3cqZAo" node="71_7HOKW75K" resolve="e" />
                </node>
              </node>
              <node concept="3clFbF" id="71_7HOKWcOr" role="3cqZAp">
                <node concept="2YIFZM" id="71_7HOKWcOy" role="3clFbG">
                  <ref role="37wK5l" to="jkm4:~Messages.showErrorDialog(com.intellij.openapi.project.Project,java.lang.String,java.lang.String)" resolve="showErrorDialog" />
                  <ref role="1Pybhc" to="jkm4:~Messages" resolve="Messages" />
                  <node concept="37vLTw" id="2BHiRxeuIyL" role="37wK5m">
                    <ref role="3cqZAo" node="1crbmp8Of6C" resolve="myProject" />
                  </node>
                  <node concept="3cpWs3" id="71_7HOKWg8M" role="37wK5m">
                    <node concept="2OqwBi" id="71_7HOKWg8Q" role="3uHU7w">
                      <node concept="37vLTw" id="3GM_nagT_$w" role="2Oq$k0">
                        <ref role="3cqZAo" node="71_7HOKW75K" resolve="e" />
                      </node>
                      <node concept="liA8E" id="71_7HOKWg8U" role="2OqNvi">
                        <ref role="37wK5l" to="jlcw:~VcsException.getMessage()" resolve="getMessage" />
                      </node>
                    </node>
                    <node concept="Xl_RD" id="71_7HOKWcO_" role="3uHU7B">
                      <property role="Xl_RC" value="Can't set Git global property: " />
                    </node>
                  </node>
                  <node concept="Xl_RD" id="71_7HOKWg8L" role="37wK5m">
                    <property role="Xl_RC" value="Git Global property" />
                  </node>
                </node>
              </node>
              <node concept="3cpWs6" id="71_7HOKW75U" role="3cqZAp">
                <node concept="Rm8GO" id="71_7HOKW75V" role="3cqZAk">
                  <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                  <ref role="Rm8GQ" node="1crbmp8Of6q" resolve="NOT_INSTALLED" />
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tmbuc" id="5HR7Kzqmxrl" role="1B3o_S" />
      <node concept="2AHcQZ" id="5HR7Kzqmxrm" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
      <node concept="2AHcQZ" id="3tYsUK_UpYb" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="5HR7Kzqmxrn" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getActionTitle" />
      <node concept="17QB3L" id="5HR7Kzqmxro" role="3clF45" />
      <node concept="3Tm1VV" id="5HR7Kzqmxrp" role="1B3o_S" />
      <node concept="3clFbS" id="5HR7Kzqmxrq" role="3clF47">
        <node concept="3clFbF" id="5HR7Kzqmxrr" role="3cqZAp">
          <node concept="Xl_RD" id="5HR7Kzqmxrs" role="3clFbG">
            <property role="Xl_RC" value="Git global autocrlf setting (~/.gitconfig)" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_UpYd" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="71_7HOKWg9u" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getActionTooltip" />
      <node concept="17QB3L" id="71_7HOKWg9v" role="3clF45" />
      <node concept="3Tm1VV" id="71_7HOKWg9w" role="1B3o_S" />
      <node concept="3clFbS" id="71_7HOKWg9x" role="3clF47">
        <node concept="3clFbF" id="71_7HOKWg9_" role="3cqZAp">
          <node concept="Xl_RD" id="71_7HOKWg9A" role="3clFbG">
            <property role="Xl_RC" value="Set core.autocrlf to input" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="71_7HOKWg9y" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="5HR7Kzqmxrt" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="getAffectedVcsName" />
      <node concept="17QB3L" id="5HR7Kzqmxru" role="3clF45" />
      <node concept="3Tm1VV" id="5HR7Kzqmxrv" role="1B3o_S" />
      <node concept="3clFbS" id="5HR7Kzqmxrw" role="3clF47">
        <node concept="3clFbF" id="5HR7Kzqmxrx" role="3cqZAp">
          <node concept="Xl_RD" id="5HR7Kzqmxry" role="3clFbG">
            <property role="Xl_RC" value="Git" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="3tYsUK_UpYc" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
  </node>
  <node concept="312cEu" id="5k0aSfJ$Ogm">
    <property role="TrG5h" value="MergeDriverOptionsDialog" />
    <node concept="3Tm1VV" id="5k0aSfJ$Oi7" role="1B3o_S" />
    <node concept="3uibUv" id="5k0aSfJ$OlN" role="1zkMxy">
      <ref role="3uigEE" to="jkm4:~DialogWrapper" resolve="DialogWrapper" />
    </node>
    <node concept="312cEg" id="5k0aSfJ$OhN" role="jymVt">
      <property role="TrG5h" value="myPanel" />
      <node concept="3Tm6S6" id="5k0aSfJ$OhO" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$OhP" role="1tU5fm">
        <ref role="3uigEE" to="dxuu:~JPanel" resolve="JPanel" />
      </node>
      <node concept="2ShNRf" id="5k0aSfJ$OhQ" role="33vP2m">
        <node concept="1pGfFk" id="5k0aSfJ$OhR" role="2ShVmc">
          <ref role="37wK5l" to="dxuu:~JPanel.&lt;init&gt;(java.awt.LayoutManager)" resolve="JPanel" />
          <node concept="2ShNRf" id="5k0aSfJ$OhS" role="37wK5m">
            <node concept="1pGfFk" id="5k0aSfJ$OhT" role="2ShVmc">
              <ref role="37wK5l" to="z60i:~GridLayout.&lt;init&gt;(int,int)" resolve="GridLayout" />
              <node concept="3cmrfG" id="5k0aSfJ$OhU" role="37wK5m">
                <property role="3cmrfH" value="0" />
              </node>
              <node concept="3cmrfG" id="5k0aSfJ$OhV" role="37wK5m">
                <property role="3cmrfH" value="1" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="312cEg" id="5k0aSfJ$OhW" role="jymVt">
      <property role="TrG5h" value="myMainPanel" />
      <node concept="3Tm6S6" id="5k0aSfJ$OhX" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$OhY" role="1tU5fm">
        <ref role="3uigEE" to="dxuu:~JPanel" resolve="JPanel" />
      </node>
      <node concept="2ShNRf" id="5k0aSfJ$OhZ" role="33vP2m">
        <node concept="1pGfFk" id="5k0aSfJ$Oi0" role="2ShVmc">
          <ref role="37wK5l" to="dxuu:~JPanel.&lt;init&gt;(java.awt.LayoutManager)" resolve="JPanel" />
          <node concept="2ShNRf" id="5k0aSfJ$Oi1" role="37wK5m">
            <node concept="1pGfFk" id="5k0aSfJ$Oi2" role="2ShVmc">
              <ref role="37wK5l" to="z60i:~FlowLayout.&lt;init&gt;(int)" resolve="FlowLayout" />
              <node concept="10M0yZ" id="5k0aSfJ$Oi3" role="37wK5m">
                <ref role="3cqZAo" to="z60i:~FlowLayout.LEFT" resolve="LEFT" />
                <ref role="1PxDUh" to="z60i:~FlowLayout" resolve="FlowLayout" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="312cEg" id="5k0aSfJ$Olp" role="jymVt">
      <property role="TrG5h" value="myGitFixes" />
      <node concept="3Tm6S6" id="5k0aSfJ$Olq" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$Olr" role="1tU5fm">
        <ref role="3uigEE" node="5k0aSfJ$Ogn" resolve="MergeDriverOptionsDialog.InstallerCheckBox" />
        <node concept="3uibUv" id="5k0aSfJ$Ols" role="11_B2D">
          <ref role="3uigEE" node="5HR7KzqmxlV" resolve="GitGlobalConfigFixesInstaller" />
        </node>
      </node>
    </node>
    <node concept="312cEg" id="5k0aSfJ$Olt" role="jymVt">
      <property role="TrG5h" value="myGitDriver" />
      <node concept="3Tm6S6" id="5k0aSfJ$Olu" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$Olv" role="1tU5fm">
        <ref role="3uigEE" node="5k0aSfJ$Ogn" resolve="MergeDriverOptionsDialog.InstallerCheckBox" />
        <node concept="3uibUv" id="5k0aSfJ$Olw" role="11_B2D">
          <ref role="3uigEE" node="vM_ZBYYzCM" resolve="GitMergeDriverInstaller" />
        </node>
      </node>
    </node>
    <node concept="312cEg" id="5k0aSfJ$Olx" role="jymVt">
      <property role="TrG5h" value="myGitRepos" />
      <node concept="3Tm6S6" id="5k0aSfJ$Oly" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$Olz" role="1tU5fm">
        <ref role="3uigEE" node="5k0aSfJ$Ogn" resolve="MergeDriverOptionsDialog.InstallerCheckBox" />
        <node concept="3uibUv" id="5k0aSfJ$Ol$" role="11_B2D">
          <ref role="3uigEE" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
        </node>
      </node>
    </node>
    <node concept="3clFbW" id="5k0aSfJ$Oi8" role="jymVt">
      <node concept="3cqZAl" id="5k0aSfJ$Oi9" role="3clF45" />
      <node concept="3Tm1VV" id="5k0aSfJ$Oia" role="1B3o_S" />
      <node concept="3clFbS" id="5k0aSfJ$Oib" role="3clF47">
        <node concept="XkiVB" id="5k0aSfJ$Oic" role="3cqZAp">
          <ref role="37wK5l" to="jkm4:~DialogWrapper.&lt;init&gt;(com.intellij.openapi.project.Project)" resolve="DialogWrapper" />
          <node concept="37vLTw" id="2BHiRxgm5J7" role="37wK5m">
            <ref role="3cqZAo" node="5k0aSfJ$Ok3" resolve="project" />
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$Qd$" role="3cqZAp">
          <node concept="1rXfSq" id="4hiugqyz5HO" role="3clFbG">
            <ref role="37wK5l" to="jkm4:~DialogWrapper.setTitle(java.lang.String)" resolve="setTitle" />
            <node concept="Xl_RD" id="5k0aSfJ$Oih" role="37wK5m">
              <property role="Xl_RC" value="MPS VCS Add-ons" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="5k0aSfJ$Oii" role="3cqZAp">
          <node concept="1PaTwC" id="ATZLwXomtV" role="1aUNEU">
            <node concept="3oM_SD" id="ATZLwXomtW" role="1PaTwD">
              <property role="3oM_SC" value="TODO" />
            </node>
            <node concept="3oM_SD" id="ATZLwXomtX" role="1PaTwD">
              <property role="3oM_SC" value="get" />
            </node>
            <node concept="3oM_SD" id="ATZLwXomtY" role="1PaTwD">
              <property role="3oM_SC" value="rid" />
            </node>
            <node concept="3oM_SD" id="ATZLwXomtZ" role="1PaTwD">
              <property role="3oM_SC" value="of" />
            </node>
            <node concept="3oM_SD" id="ATZLwXomu0" role="1PaTwD">
              <property role="3oM_SC" value="code" />
            </node>
            <node concept="3oM_SD" id="ATZLwXomu1" role="1PaTwD">
              <property role="3oM_SC" value="duplication" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$Oio" role="3cqZAp">
          <node concept="37vLTI" id="5k0aSfJ$Oip" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuHr5" role="37vLTJ">
              <ref role="3cqZAo" node="5k0aSfJ$Olp" resolve="myGitFixes" />
            </node>
            <node concept="2ShNRf" id="5k0aSfJ$Oir" role="37vLTx">
              <node concept="1pGfFk" id="5k0aSfJ$Ois" role="2ShVmc">
                <ref role="37wK5l" node="5k0aSfJ$Oho" resolve="MergeDriverOptionsDialog.InstallerCheckBox" />
                <node concept="37vLTw" id="7uJhfkqmV_N" role="37wK5m">
                  <ref role="3cqZAo" node="7uJhfkqm9Ht" resolve="gitFixes" />
                </node>
                <node concept="3uibUv" id="5k0aSfJ$Oiw" role="1pMfVU">
                  <ref role="3uigEE" node="5HR7KzqmxlV" resolve="GitGlobalConfigFixesInstaller" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$Oix" role="3cqZAp">
          <node concept="37vLTI" id="5k0aSfJ$Oiy" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuHsr" role="37vLTJ">
              <ref role="3cqZAo" node="5k0aSfJ$Olt" resolve="myGitDriver" />
            </node>
            <node concept="2ShNRf" id="5k0aSfJ$Oi$" role="37vLTx">
              <node concept="1pGfFk" id="5k0aSfJ$Oi_" role="2ShVmc">
                <ref role="37wK5l" node="5k0aSfJ$Oho" resolve="MergeDriverOptionsDialog.InstallerCheckBox" />
                <node concept="37vLTw" id="7uJhfkqn6gl" role="37wK5m">
                  <ref role="3cqZAo" node="7uJhfkqmc_U" resolve="gitDriver" />
                </node>
                <node concept="3uibUv" id="5k0aSfJ$OiD" role="1pMfVU">
                  <ref role="3uigEE" node="vM_ZBYYzCM" resolve="GitMergeDriverInstaller" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$OiE" role="3cqZAp">
          <node concept="37vLTI" id="5k0aSfJ$OiF" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuyML" role="37vLTJ">
              <ref role="3cqZAo" node="5k0aSfJ$Olx" resolve="myGitRepos" />
            </node>
            <node concept="2ShNRf" id="5k0aSfJ$OiH" role="37vLTx">
              <node concept="1pGfFk" id="5k0aSfJ$OiI" role="2ShVmc">
                <ref role="37wK5l" node="5k0aSfJ$Oho" resolve="MergeDriverOptionsDialog.InstallerCheckBox" />
                <node concept="37vLTw" id="7uJhfkqngp5" role="37wK5m">
                  <ref role="3cqZAo" node="7uJhfkqmgft" resolve="gitRepos" />
                </node>
                <node concept="3uibUv" id="5k0aSfJ$OiM" role="1pMfVU">
                  <ref role="3uigEE" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="5k0aSfJ$Ojl" role="3cqZAp" />
        <node concept="3clFbF" id="5k0aSfJ$Ojm" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$Ojn" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeukEn" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$Olp" resolve="myGitFixes" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$Ojp" role="2OqNvi">
              <ref role="37wK5l" node="5k0aSfJ$Ogo" resolve="addIfNeeded" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$Ojq" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$Ojr" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeumW9" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$Olt" resolve="myGitDriver" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$Ojt" role="2OqNvi">
              <ref role="37wK5l" to="dxuu:~AbstractButton.addItemListener(java.awt.event.ItemListener)" resolve="addItemListener" />
              <node concept="1bVj0M" id="5k0aSfJ$Oju" role="37wK5m">
                <node concept="37vLTG" id="5k0aSfJ$Ojv" role="1bW2Oz">
                  <property role="TrG5h" value="e" />
                  <node concept="3uibUv" id="5k0aSfJ$Ojw" role="1tU5fm">
                    <ref role="3uigEE" to="hyam:~ItemEvent" resolve="ItemEvent" />
                  </node>
                </node>
                <node concept="3clFbS" id="5k0aSfJ$Ojx" role="1bW5cS">
                  <node concept="3clFbF" id="5k0aSfJ$Ojy" role="3cqZAp">
                    <node concept="2OqwBi" id="5k0aSfJ$Ojz" role="3clFbG">
                      <node concept="37vLTw" id="2BHiRxeuvHh" role="2Oq$k0">
                        <ref role="3cqZAo" node="5k0aSfJ$Olx" resolve="myGitRepos" />
                      </node>
                      <node concept="liA8E" id="5k0aSfJ$Oj_" role="2OqNvi">
                        <ref role="37wK5l" to="dxuu:~AbstractButton.setEnabled(boolean)" resolve="setEnabled" />
                        <node concept="2OqwBi" id="5k0aSfJ$OjA" role="37wK5m">
                          <node concept="37vLTw" id="2BHiRxeuXc6" role="2Oq$k0">
                            <ref role="3cqZAo" node="5k0aSfJ$Olt" resolve="myGitDriver" />
                          </node>
                          <node concept="liA8E" id="5k0aSfJ$OjC" role="2OqNvi">
                            <ref role="37wK5l" to="dxuu:~AbstractButton.isSelected()" resolve="isSelected" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$OjD" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$OjE" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuWRy" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$Olt" resolve="myGitDriver" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$OjG" role="2OqNvi">
              <ref role="37wK5l" node="5k0aSfJ$Ogo" resolve="addIfNeeded" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$OjH" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$OjI" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuNZF" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$Olx" resolve="myGitRepos" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$OjK" role="2OqNvi">
              <ref role="37wK5l" node="5k0aSfJ$Ogo" resolve="addIfNeeded" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$OjY" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$OjZ" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuftz" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$OhW" resolve="myMainPanel" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$Ok1" role="2OqNvi">
              <ref role="37wK5l" to="z60i:~Container.add(java.awt.Component)" resolve="add" />
              <node concept="37vLTw" id="2BHiRxeuHh1" role="37wK5m">
                <ref role="3cqZAo" node="5k0aSfJ$OhN" resolve="myPanel" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="3MSa_cWg2G6" role="3cqZAp">
          <node concept="3cpWsn" id="3MSa_cWg2G7" role="3cpWs9">
            <property role="TrG5h" value="size" />
            <property role="3TUv4t" value="true" />
            <node concept="3uibUv" id="3MSa_cWg2G8" role="1tU5fm">
              <ref role="3uigEE" to="z60i:~Dimension" resolve="Dimension" />
            </node>
            <node concept="2OqwBi" id="3MSa_cWg2G9" role="33vP2m">
              <node concept="2YIFZM" id="3MSa_cWg54Q" role="2Oq$k0">
                <ref role="37wK5l" to="zn9m:~DimensionService.getInstance()" resolve="getInstance" />
                <ref role="1Pybhc" to="zn9m:~DimensionService" resolve="DimensionService" />
              </node>
              <node concept="liA8E" id="3MSa_cWg2Gb" role="2OqNvi">
                <ref role="37wK5l" to="zn9m:~DimensionService.getSize(java.lang.String)" resolve="getSize" />
                <node concept="1rXfSq" id="4hiugqyzhQ5" role="37wK5m">
                  <ref role="37wK5l" node="7gZ8qByTvch" resolve="getDimensionServiceKey" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="3MSa_cWg3U6" role="3cqZAp">
          <node concept="3clFbC" id="3MSa_cWg3U7" role="3clFbw">
            <node concept="37vLTw" id="3GM_nagTyIN" role="3uHU7B">
              <ref role="3cqZAo" node="3MSa_cWg2G7" resolve="size" />
            </node>
            <node concept="10Nm6u" id="3MSa_cWg3U9" role="3uHU7w" />
          </node>
          <node concept="3clFbS" id="3MSa_cWg3Ua" role="3clFbx">
            <node concept="3clFbF" id="3MSa_cWg3Ub" role="3cqZAp">
              <node concept="2OqwBi" id="3MSa_cWg3Uc" role="3clFbG">
                <node concept="2YIFZM" id="3MSa_cWg54T" role="2Oq$k0">
                  <ref role="1Pybhc" to="zn9m:~DimensionService" resolve="DimensionService" />
                  <ref role="37wK5l" to="zn9m:~DimensionService.getInstance()" resolve="getInstance" />
                </node>
                <node concept="liA8E" id="3MSa_cWg3Ue" role="2OqNvi">
                  <ref role="37wK5l" to="zn9m:~DimensionService.setSize(java.lang.String,java.awt.Dimension)" resolve="setSize" />
                  <node concept="1rXfSq" id="4hiugqyzhvz" role="37wK5m">
                    <ref role="37wK5l" node="7gZ8qByTvch" resolve="getDimensionServiceKey" />
                  </node>
                  <node concept="2ShNRf" id="3MSa_cWg3Ug" role="37wK5m">
                    <node concept="1pGfFk" id="3MSa_cWg3Uh" role="2ShVmc">
                      <ref role="37wK5l" to="z60i:~Dimension.&lt;init&gt;(int,int)" resolve="Dimension" />
                      <node concept="3cmrfG" id="3MSa_cWg54V" role="37wK5m">
                        <property role="3cmrfH" value="600" />
                      </node>
                      <node concept="3cmrfG" id="3MSa_cWg3Uj" role="37wK5m">
                        <property role="3cmrfH" value="200" />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="3Hr9HJ1CPN8" role="3cqZAp" />
        <node concept="3clFbF" id="5k0aSfJ$QdH" role="3cqZAp">
          <node concept="1rXfSq" id="4hiugqyzeXB" role="3clFbG">
            <ref role="37wK5l" to="jkm4:~DialogWrapper.init()" resolve="init" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="5k0aSfJ$Ok3" role="3clF46">
        <property role="TrG5h" value="project" />
        <node concept="3uibUv" id="5k0aSfJ$Ok4" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
      <node concept="37vLTG" id="7uJhfkqm9Ht" role="3clF46">
        <property role="TrG5h" value="gitFixes" />
        <node concept="3uibUv" id="7uJhfkqm9Hu" role="1tU5fm">
          <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
          <node concept="3uibUv" id="7uJhfkqm9Hv" role="11_B2D">
            <ref role="3uigEE" node="5HR7KzqmxlV" resolve="GitGlobalConfigFixesInstaller" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="7uJhfkqmc_U" role="3clF46">
        <property role="TrG5h" value="gitDriver" />
        <node concept="3uibUv" id="7uJhfkqmc_V" role="1tU5fm">
          <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
          <node concept="3uibUv" id="7uJhfkqmc_W" role="11_B2D">
            <ref role="3uigEE" node="vM_ZBYYzCM" resolve="GitMergeDriverInstaller" />
          </node>
        </node>
      </node>
      <node concept="37vLTG" id="7uJhfkqmgft" role="3clF46">
        <property role="TrG5h" value="gitRepos" />
        <node concept="3uibUv" id="7uJhfkqmgfu" role="1tU5fm">
          <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
          <node concept="3uibUv" id="7uJhfkqmgfv" role="11_B2D">
            <ref role="3uigEE" node="vM_ZBYYyRC" resolve="GitRepositoriesInstaller" />
          </node>
        </node>
      </node>
    </node>
    <node concept="3clFb_" id="5k0aSfJ$YhV" role="jymVt">
      <property role="1EzhhJ" value="false" />
      <property role="TrG5h" value="createCenterPanel" />
      <property role="DiZV1" value="false" />
      <node concept="3Tmbuc" id="5k0aSfJ$YhW" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$YhX" role="3clF45">
        <ref role="3uigEE" to="dxuu:~JComponent" resolve="JComponent" />
      </node>
      <node concept="2AHcQZ" id="5k0aSfJ$YhY" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~Nullable" resolve="Nullable" />
      </node>
      <node concept="3clFbS" id="5k0aSfJ$YhZ" role="3clF47">
        <node concept="3clFbF" id="5k0aSfJ$Yie" role="3cqZAp">
          <node concept="37vLTw" id="2BHiRxeuktU" role="3clFbG">
            <ref role="3cqZAo" node="5k0aSfJ$OhW" resolve="myMainPanel" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="5thCTiiRO4J" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="7gZ8qByTvch" role="jymVt">
      <property role="TrG5h" value="getDimensionServiceKey" />
      <node concept="17QB3L" id="6sqsxb$DoVY" role="3clF45" />
      <node concept="3Tm1VV" id="7gZ8qByTvcj" role="1B3o_S" />
      <node concept="3clFbS" id="7gZ8qByTvck" role="3clF47">
        <node concept="3cpWs6" id="7gZ8qByTvcU" role="3cqZAp">
          <node concept="Xl_RD" id="7gZ8qByTvd8" role="3cqZAk">
            <property role="Xl_RC" value="#jetbrains.mps.vcs.mergedriver.MergeDriverOptionDialog" />
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="5thCTiiRO4H" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="5k0aSfJ$Yik" role="jymVt">
      <property role="TrG5h" value="doOKAction" />
      <node concept="3cqZAl" id="5k0aSfJ$Yil" role="3clF45" />
      <node concept="3Tmbuc" id="5k0aSfJ$Yis" role="1B3o_S" />
      <node concept="3clFbS" id="5k0aSfJ$Yin" role="3clF47">
        <node concept="3clFbF" id="5k0aSfJ$YiB" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$YiC" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeuE3v" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$Olp" resolve="myGitFixes" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$YiE" role="2OqNvi">
              <ref role="37wK5l" node="5k0aSfJ$Oh1" resolve="installIfNeeded" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$YiF" role="3cqZAp">
          <node concept="2OqwBi" id="5k0aSfJ$YiG" role="3clFbG">
            <node concept="37vLTw" id="2BHiRxeunlN" role="2Oq$k0">
              <ref role="3cqZAo" node="5k0aSfJ$Olt" resolve="myGitDriver" />
            </node>
            <node concept="liA8E" id="5k0aSfJ$YiI" role="2OqNvi">
              <ref role="37wK5l" node="5k0aSfJ$Oh1" resolve="installIfNeeded" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="5k0aSfJ$YiJ" role="3cqZAp">
          <node concept="3clFbS" id="5k0aSfJ$YiK" role="3clFbx">
            <node concept="3clFbF" id="5k0aSfJ$YiL" role="3cqZAp">
              <node concept="2OqwBi" id="5k0aSfJ$YiM" role="3clFbG">
                <node concept="37vLTw" id="2BHiRxeuKje" role="2Oq$k0">
                  <ref role="3cqZAo" node="5k0aSfJ$Olx" resolve="myGitRepos" />
                </node>
                <node concept="liA8E" id="5k0aSfJ$YiO" role="2OqNvi">
                  <ref role="37wK5l" node="5k0aSfJ$Oh1" resolve="installIfNeeded" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbC" id="5k0aSfJ$YiP" role="3clFbw">
            <node concept="Rm8GO" id="5k0aSfJ$YiQ" role="3uHU7w">
              <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
              <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
            </node>
            <node concept="2OqwBi" id="5k0aSfJ$YiR" role="3uHU7B">
              <node concept="2OqwBi" id="5k0aSfJ$YiS" role="2Oq$k0">
                <node concept="37vLTw" id="2BHiRxeuM$v" role="2Oq$k0">
                  <ref role="3cqZAo" node="5k0aSfJ$Olt" resolve="myGitDriver" />
                </node>
                <node concept="2OwXpG" id="5k0aSfJ$YiU" role="2OqNvi">
                  <ref role="2Oxat5" node="5k0aSfJ$Ohk" resolve="myInstaller" />
                </node>
              </node>
              <node concept="liA8E" id="5k0aSfJ$YiV" role="2OqNvi">
                <ref role="37wK5l" node="1crbmp8Of6X" resolve="getCurrentState" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="5k0aSfJ$Yjh" role="3cqZAp">
          <node concept="1rXfSq" id="4hiugqyz5Ky" role="3clFbG">
            <ref role="37wK5l" to="jkm4:~DialogWrapper.close(int)" resolve="close" />
            <node concept="10M0yZ" id="5k0aSfJ$Yjj" role="37wK5m">
              <ref role="1PxDUh" to="jkm4:~DialogWrapper" resolve="DialogWrapper" />
              <ref role="3cqZAo" to="jkm4:~DialogWrapper.OK_EXIT_CODE" resolve="OK_EXIT_CODE" />
            </node>
          </node>
        </node>
      </node>
      <node concept="2AHcQZ" id="5thCTiiRzFY" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="3clFb_" id="BjUsE2KXgy" role="jymVt">
      <property role="TrG5h" value="createActions" />
      <node concept="3Tmbuc" id="BjUsE2KXgz" role="1B3o_S" />
      <node concept="3clFbS" id="BjUsE2KXg$" role="3clF47">
        <node concept="3cpWs8" id="BjUsE2KXg_" role="3cqZAp">
          <node concept="3cpWsn" id="BjUsE2KXgA" role="3cpWs9">
            <property role="TrG5h" value="actions" />
            <node concept="_YKpA" id="BjUsE2KXgB" role="1tU5fm">
              <node concept="3uibUv" id="BjUsE2KXgC" role="_ZDj9">
                <ref role="3uigEE" to="dxuu:~Action" resolve="Action" />
              </node>
            </node>
            <node concept="2ShNRf" id="BjUsE2KXgD" role="33vP2m">
              <node concept="Tc6Ow" id="BjUsE2KXgE" role="2ShVmc">
                <node concept="3uibUv" id="BjUsE2KXgF" role="HW$YZ">
                  <ref role="3uigEE" to="dxuu:~Action" resolve="Action" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="BjUsE2KXgG" role="3cqZAp">
          <node concept="2OqwBi" id="BjUsE2KXgH" role="3clFbG">
            <node concept="37vLTw" id="3GM_nagTrzh" role="2Oq$k0">
              <ref role="3cqZAo" node="BjUsE2KXgA" resolve="actions" />
            </node>
            <node concept="TSZUe" id="BjUsE2KXgJ" role="2OqNvi">
              <node concept="1rXfSq" id="4hiugqyyZyD" role="25WWJ7">
                <ref role="37wK5l" to="jkm4:~DialogWrapper.getOKAction()" resolve="getOKAction" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="BjUsE2KXgL" role="3cqZAp">
          <node concept="2OqwBi" id="BjUsE2KXgM" role="3clFbG">
            <node concept="37vLTw" id="3GM_nagTvNb" role="2Oq$k0">
              <ref role="3cqZAo" node="BjUsE2KXgA" resolve="actions" />
            </node>
            <node concept="TSZUe" id="BjUsE2KXgO" role="2OqNvi">
              <node concept="1rXfSq" id="4hiugqyzeGm" role="25WWJ7">
                <ref role="37wK5l" to="jkm4:~DialogWrapper.getCancelAction()" resolve="getCancelAction" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="BjUsE2KXgQ" role="3cqZAp">
          <node concept="2OqwBi" id="BjUsE2KXgR" role="3cqZAk">
            <node concept="37vLTw" id="3GM_nagTBnZ" role="2Oq$k0">
              <ref role="3cqZAo" node="BjUsE2KXgA" resolve="actions" />
            </node>
            <node concept="3_kTaI" id="BjUsE2KXgT" role="2OqNvi" />
          </node>
        </node>
      </node>
      <node concept="10Q1$e" id="BjUsE2KXgU" role="3clF45">
        <node concept="3uibUv" id="BjUsE2KXgV" role="10Q1$1">
          <ref role="3uigEE" to="dxuu:~Action" resolve="Action" />
        </node>
      </node>
      <node concept="2AHcQZ" id="SERxxVUPjN" role="2AJF6D">
        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
      </node>
      <node concept="2AHcQZ" id="5thCTiiRO4I" role="2AJF6D">
        <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
      </node>
    </node>
    <node concept="312cEu" id="5k0aSfJ$Ogn" role="jymVt">
      <property role="TrG5h" value="InstallerCheckBox" />
      <property role="2bfB8j" value="true" />
      <node concept="3Tm6S6" id="5k0aSfJ$Ohn" role="1B3o_S" />
      <node concept="3uibUv" id="5k0aSfJ$OhK" role="1zkMxy">
        <ref role="3uigEE" to="dxuu:~JCheckBox" resolve="JCheckBox" />
      </node>
      <node concept="16euLQ" id="5k0aSfJ$OhL" role="16eVyc">
        <property role="TrG5h" value="I" />
        <node concept="3uibUv" id="5k0aSfJ$OhM" role="3ztrMU">
          <ref role="3uigEE" node="1crbmp8Of6i" resolve="AbstractInstaller" />
        </node>
      </node>
      <node concept="312cEg" id="5k0aSfJ$Ohk" role="jymVt">
        <property role="TrG5h" value="myInstaller" />
        <node concept="3Tm6S6" id="5k0aSfJ$Ohl" role="1B3o_S" />
        <node concept="16syzq" id="5k0aSfJ$Ohm" role="1tU5fm">
          <ref role="16sUi3" node="5k0aSfJ$OhL" resolve="I" />
        </node>
      </node>
      <node concept="312cEg" id="7uJhfkqmpul" role="jymVt">
        <property role="TrG5h" value="myState" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="7uJhfkqmpun" role="1tU5fm">
          <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
        </node>
        <node concept="3Tm6S6" id="7uJhfkqmpuo" role="1B3o_S" />
      </node>
      <node concept="312cEg" id="7uJhfkqmpup" role="jymVt">
        <property role="TrG5h" value="myTooltip" />
        <property role="3TUv4t" value="true" />
        <node concept="17QB3L" id="7uJhfkqovA1" role="1tU5fm" />
        <node concept="3Tm6S6" id="7uJhfkqmpus" role="1B3o_S" />
      </node>
      <node concept="3clFbW" id="5k0aSfJ$Oho" role="jymVt">
        <node concept="3cqZAl" id="5k0aSfJ$Ohp" role="3clF45" />
        <node concept="3Tm1VV" id="5k0aSfJ$Ohq" role="1B3o_S" />
        <node concept="3clFbS" id="5k0aSfJ$Ohr" role="3clF47">
          <node concept="XkiVB" id="5k0aSfJ$Ohs" role="3cqZAp">
            <ref role="37wK5l" to="dxuu:~JCheckBox.&lt;init&gt;(java.lang.String)" resolve="JCheckBox" />
            <node concept="3cpWs3" id="5k0aSfJ$Oht" role="37wK5m">
              <node concept="2OqwBi" id="5k0aSfJ$Ohu" role="3uHU7B">
                <node concept="37vLTw" id="2BHiRxgl9_L" role="2Oq$k0">
                  <ref role="3cqZAo" node="5k0aSfJ$OhI" resolve="prepared" />
                </node>
                <node concept="2OwXpG" id="7uJhfkqm$$k" role="2OqNvi">
                  <ref role="2Oxat5" node="7uJhfkqlZ6K" resolve="title" />
                </node>
              </node>
              <node concept="1eOMI4" id="5k0aSfJ$Ohx" role="3uHU7w">
                <node concept="3K4zz7" id="5k0aSfJ$Ohy" role="1eOMHV">
                  <node concept="3clFbC" id="5k0aSfJ$Oh_" role="3K4Cdx">
                    <node concept="2OqwBi" id="5k0aSfJ$OhB" role="3uHU7B">
                      <node concept="37vLTw" id="2BHiRxglXSu" role="2Oq$k0">
                        <ref role="3cqZAo" node="5k0aSfJ$OhI" resolve="prepared" />
                      </node>
                      <node concept="2OwXpG" id="7uJhfkqm$CI" role="2OqNvi">
                        <ref role="2Oxat5" node="7uJhfkqlZ6H" resolve="state" />
                      </node>
                    </node>
                    <node concept="Rm8GO" id="5k0aSfJ$OhA" role="3uHU7w">
                      <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                      <ref role="Rm8GQ" node="1crbmp8Of6r" resolve="OUTDATED" />
                    </node>
                  </node>
                  <node concept="Xl_RD" id="5k0aSfJ$Ohz" role="3K4E3e">
                    <property role="Xl_RC" value=" (update)" />
                  </node>
                  <node concept="Xl_RD" id="5k0aSfJ$Oh$" role="3K4GZi">
                    <property role="Xl_RC" value="" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="5k0aSfJ$OhE" role="3cqZAp">
            <node concept="37vLTI" id="5k0aSfJ$OhF" role="3clFbG">
              <node concept="37vLTw" id="2BHiRxeufTv" role="37vLTJ">
                <ref role="3cqZAo" node="5k0aSfJ$Ohk" resolve="myInstaller" />
              </node>
              <node concept="2OqwBi" id="7uJhfkqm$n5" role="37vLTx">
                <node concept="37vLTw" id="2BHiRxgm81K" role="2Oq$k0">
                  <ref role="3cqZAo" node="5k0aSfJ$OhI" resolve="prepared" />
                </node>
                <node concept="2OwXpG" id="7uJhfkqm$n6" role="2OqNvi">
                  <ref role="2Oxat5" node="7uJhfkqlZ6E" resolve="installer" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="7uJhfkqm$5e" role="3cqZAp">
            <node concept="37vLTI" id="7uJhfkqm$5f" role="3clFbG">
              <node concept="37vLTw" id="7uJhfkqm$5g" role="37vLTJ">
                <ref role="3cqZAo" node="7uJhfkqmpul" resolve="myState" />
              </node>
              <node concept="2OqwBi" id="7uJhfkqm$rv" role="37vLTx">
                <node concept="37vLTw" id="7uJhfkqm$ru" role="2Oq$k0">
                  <ref role="3cqZAo" node="5k0aSfJ$OhI" resolve="prepared" />
                </node>
                <node concept="2OwXpG" id="7uJhfkqm$rw" role="2OqNvi">
                  <ref role="2Oxat5" node="7uJhfkqlZ6H" resolve="state" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="7uJhfkqm$5i" role="3cqZAp">
            <node concept="37vLTI" id="7uJhfkqm$5j" role="3clFbG">
              <node concept="37vLTw" id="7uJhfkqm$5k" role="37vLTJ">
                <ref role="3cqZAo" node="7uJhfkqmpup" resolve="myTooltip" />
              </node>
              <node concept="2OqwBi" id="7uJhfkqm$vT" role="37vLTx">
                <node concept="37vLTw" id="7uJhfkqm$vS" role="2Oq$k0">
                  <ref role="3cqZAo" node="5k0aSfJ$OhI" resolve="prepared" />
                </node>
                <node concept="2OwXpG" id="7uJhfkqm$vU" role="2OqNvi">
                  <ref role="2Oxat5" node="7uJhfkqlZ6N" resolve="tooltip" />
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="37vLTG" id="5k0aSfJ$OhI" role="3clF46">
          <property role="TrG5h" value="prepared" />
          <node concept="3uibUv" id="7uJhfkqmm_v" role="1tU5fm">
            <ref role="3uigEE" node="7uJhfkqlZ6B" resolve="MergeDriverOptionsDialog.PreparedInstaller" />
            <node concept="16syzq" id="5k0aSfJ$OhJ" role="11_B2D">
              <ref role="16sUi3" node="5k0aSfJ$OhL" resolve="I" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="5k0aSfJ$Ogo" role="jymVt">
        <property role="TrG5h" value="addIfNeeded" />
        <node concept="3cqZAl" id="5k0aSfJ$Ogp" role="3clF45" />
        <node concept="3Tm6S6" id="5k0aSfJ$Ogq" role="1B3o_S" />
        <node concept="3clFbS" id="5k0aSfJ$Ogr" role="3clF47">
          <node concept="3clFbJ" id="5k0aSfJ$Ogy" role="3cqZAp">
            <node concept="3y3z36" id="2tgtxPQ8DUp" role="3clFbw">
              <node concept="37vLTw" id="3GM_nagTxQ8" role="3uHU7B">
                <ref role="3cqZAo" node="7uJhfkqmpul" resolve="myState" />
              </node>
              <node concept="Rm8GO" id="SERxxVTsxf" role="3uHU7w">
                <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
              </node>
            </node>
            <node concept="3clFbS" id="5k0aSfJ$Ogz" role="3clFbx">
              <node concept="3clFbF" id="5k0aSfJ$Og$" role="3cqZAp">
                <node concept="2OqwBi" id="5k0aSfJ$Og_" role="3clFbG">
                  <node concept="37vLTw" id="2BHiRxeulaf" role="2Oq$k0">
                    <ref role="3cqZAo" node="5k0aSfJ$OhN" resolve="myPanel" />
                  </node>
                  <node concept="liA8E" id="5k0aSfJ$OgB" role="2OqNvi">
                    <ref role="37wK5l" to="z60i:~Container.add(java.awt.Component)" resolve="add" />
                    <node concept="Xjq3P" id="5k0aSfJ$OgC" role="37wK5m" />
                  </node>
                </node>
              </node>
              <node concept="3clFbF" id="5k0aSfJ$OgQ" role="3cqZAp">
                <node concept="1rXfSq" id="4hiugqyzf9I" role="3clFbG">
                  <ref role="37wK5l" to="dxuu:~JComponent.setToolTipText(java.lang.String)" resolve="setToolTipText" />
                  <node concept="37vLTw" id="7uJhfkqmJsg" role="37wK5m">
                    <ref role="3cqZAo" node="7uJhfkqmpup" resolve="myTooltip" />
                  </node>
                </node>
              </node>
              <node concept="3clFbF" id="5k0aSfJ$OgV" role="3cqZAp">
                <node concept="1rXfSq" id="4hiugqyzcbt" role="3clFbG">
                  <ref role="37wK5l" to="dxuu:~AbstractButton.setSelected(boolean)" resolve="setSelected" />
                  <node concept="3y3z36" id="6DlF3VYu3HG" role="37wK5m">
                    <node concept="37vLTw" id="3GM_nagTym$" role="3uHU7B">
                      <ref role="3cqZAo" node="7uJhfkqmpul" resolve="myState" />
                    </node>
                    <node concept="Rm8GO" id="6DlF3VYu3HH" role="3uHU7w">
                      <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                      <ref role="Rm8GQ" node="1crbmp8Of6s" resolve="INSTALLED" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3clFb_" id="5k0aSfJ$Oh1" role="jymVt">
        <property role="TrG5h" value="installIfNeeded" />
        <node concept="3cqZAl" id="5k0aSfJ$Oh2" role="3clF45" />
        <node concept="3Tm6S6" id="5k0aSfJ$Oh3" role="1B3o_S" />
        <node concept="3clFbS" id="5k0aSfJ$Oh4" role="3clF47">
          <node concept="1gVbGN" id="5vvH8dSRtoS" role="3cqZAp">
            <node concept="2YIFZM" id="5vvH8dSRtoT" role="1gVkn0">
              <ref role="37wK5l" to="3a50:~ThreadUtils.isInEDT()" resolve="isInEDT" />
              <ref role="1Pybhc" to="3a50:~ThreadUtils" resolve="ThreadUtils" />
            </node>
          </node>
          <node concept="3clFbJ" id="5k0aSfJ$Oh5" role="3cqZAp">
            <node concept="1Wc70l" id="5k0aSfJ$Oh6" role="3clFbw">
              <node concept="1rXfSq" id="4hiugqyyVe$" role="3uHU7w">
                <ref role="37wK5l" to="z60i:~Component.isEnabled()" resolve="isEnabled" />
              </node>
              <node concept="1rXfSq" id="4hiugqyz8pZ" role="3uHU7B">
                <ref role="37wK5l" to="dxuu:~AbstractButton.isSelected()" resolve="isSelected" />
              </node>
            </node>
            <node concept="3clFbS" id="5k0aSfJ$Oh9" role="3clFbx">
              <node concept="3clFbF" id="5k0aSfJ$Oha" role="3cqZAp">
                <node concept="2OqwBi" id="5k0aSfJ$Ohb" role="3clFbG">
                  <node concept="37vLTw" id="2BHiRxeumtT" role="2Oq$k0">
                    <ref role="3cqZAo" node="5k0aSfJ$Ohk" resolve="myInstaller" />
                  </node>
                  <node concept="liA8E" id="5k0aSfJ$Ohd" role="2OqNvi">
                    <ref role="37wK5l" node="1crbmp8Of71" resolve="install" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="312cEu" id="7uJhfkqlZ6B" role="jymVt">
      <property role="TrG5h" value="PreparedInstaller" />
      <node concept="16euLQ" id="7uJhfkqlZ6C" role="16eVyc">
        <property role="TrG5h" value="I" />
        <node concept="3uibUv" id="7uJhfkqlZ6D" role="3ztrMU">
          <ref role="3uigEE" node="1crbmp8Of6i" resolve="AbstractInstaller" />
        </node>
      </node>
      <node concept="312cEg" id="7uJhfkqlZ6E" role="jymVt">
        <property role="TrG5h" value="installer" />
        <property role="3TUv4t" value="true" />
        <node concept="16syzq" id="7uJhfkqlZ6G" role="1tU5fm">
          <ref role="16sUi3" node="7uJhfkqlZ6C" resolve="I" />
        </node>
      </node>
      <node concept="312cEg" id="7uJhfkqlZ6H" role="jymVt">
        <property role="TrG5h" value="state" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="7uJhfkqlZ6J" role="1tU5fm">
          <ref role="3uigEE" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
        </node>
      </node>
      <node concept="312cEg" id="7uJhfkqlZ6K" role="jymVt">
        <property role="TrG5h" value="title" />
        <property role="3TUv4t" value="true" />
        <node concept="17QB3L" id="7uJhfkqop2w" role="1tU5fm" />
      </node>
      <node concept="312cEg" id="7uJhfkqlZ6N" role="jymVt">
        <property role="TrG5h" value="tooltip" />
        <property role="3TUv4t" value="true" />
        <node concept="17QB3L" id="7uJhfkqosHf" role="1tU5fm" />
      </node>
      <node concept="3clFbW" id="7uJhfkqlZ6Q" role="jymVt">
        <node concept="3cqZAl" id="7uJhfkqlZ6R" role="3clF45" />
        <node concept="37vLTG" id="7uJhfkqlZ6S" role="3clF46">
          <property role="TrG5h" value="installer" />
          <node concept="16syzq" id="7uJhfkqlZ6T" role="1tU5fm">
            <ref role="16sUi3" node="7uJhfkqlZ6C" resolve="I" />
          </node>
        </node>
        <node concept="3clFbS" id="7uJhfkqlZ6U" role="3clF47">
          <node concept="1gVbGN" id="7uJhfkqlZ6X" role="3cqZAp">
            <node concept="3fqX7Q" id="7uJhfkqlZ6V" role="1gVkn0">
              <node concept="2YIFZM" id="7uJhfkqlZhP" role="3fr31v">
                <ref role="1Pybhc" to="3a50:~ThreadUtils" resolve="ThreadUtils" />
                <ref role="37wK5l" to="3a50:~ThreadUtils.isInEDT()" resolve="isInEDT" />
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="7uJhfkqlZ6Y" role="3cqZAp">
            <node concept="37vLTI" id="7uJhfkqlZ6Z" role="3clFbG">
              <node concept="2OqwBi" id="7uJhfkqlZ70" role="37vLTJ">
                <node concept="Xjq3P" id="7uJhfkqlZ71" role="2Oq$k0" />
                <node concept="2OwXpG" id="7uJhfkqlZ72" role="2OqNvi">
                  <ref role="2Oxat5" node="7uJhfkqlZ6E" resolve="installer" />
                </node>
              </node>
              <node concept="37vLTw" id="7uJhfkqlZ73" role="37vLTx">
                <ref role="3cqZAo" node="7uJhfkqlZ6S" resolve="installer" />
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="7uJhfkqlZ74" role="3cqZAp">
            <node concept="37vLTI" id="7uJhfkqlZ75" role="3clFbG">
              <node concept="37vLTw" id="7uJhfkqlZ76" role="37vLTJ">
                <ref role="3cqZAo" node="7uJhfkqlZ6H" resolve="state" />
              </node>
              <node concept="2OqwBi" id="7uJhfkqlZiw" role="37vLTx">
                <node concept="37vLTw" id="7uJhfkqlZhV" role="2Oq$k0">
                  <ref role="3cqZAo" node="7uJhfkqlZ6S" resolve="installer" />
                </node>
                <node concept="liA8E" id="7uJhfkqlZix" role="2OqNvi">
                  <ref role="37wK5l" node="1crbmp8Of6X" resolve="getCurrentState" />
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="7uJhfkqlZ78" role="3cqZAp">
            <node concept="37vLTI" id="7uJhfkqlZ79" role="3clFbG">
              <node concept="37vLTw" id="7uJhfkqlZ7a" role="37vLTJ">
                <ref role="3cqZAo" node="7uJhfkqlZ6K" resolve="title" />
              </node>
              <node concept="3K4zz7" id="7uJhfkqlZ7g" role="37vLTx">
                <node concept="3clFbC" id="7uJhfkqlZ7b" role="3K4Cdx">
                  <node concept="37vLTw" id="7uJhfkqlZ7c" role="3uHU7B">
                    <ref role="3cqZAo" node="7uJhfkqlZ6H" resolve="state" />
                  </node>
                  <node concept="Rm8GO" id="7uJhfkqlZi2" role="3uHU7w">
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                  </node>
                </node>
                <node concept="10Nm6u" id="7uJhfkqlZ7e" role="3K4E3e" />
                <node concept="2OqwBi" id="7uJhfkqlZiF" role="3K4GZi">
                  <node concept="37vLTw" id="7uJhfkqlZi8" role="2Oq$k0">
                    <ref role="3cqZAo" node="7uJhfkqlZ6S" resolve="installer" />
                  </node>
                  <node concept="liA8E" id="7uJhfkqlZiG" role="2OqNvi">
                    <ref role="37wK5l" node="4sODTkdev5z" resolve="getActionTitle" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="3clFbF" id="7uJhfkqlZ7h" role="3cqZAp">
            <node concept="37vLTI" id="7uJhfkqlZ7i" role="3clFbG">
              <node concept="37vLTw" id="7uJhfkqlZ7j" role="37vLTJ">
                <ref role="3cqZAo" node="7uJhfkqlZ6N" resolve="tooltip" />
              </node>
              <node concept="3K4zz7" id="7uJhfkqlZ7p" role="37vLTx">
                <node concept="3clFbC" id="7uJhfkqlZ7k" role="3K4Cdx">
                  <node concept="37vLTw" id="7uJhfkqlZ7l" role="3uHU7B">
                    <ref role="3cqZAo" node="7uJhfkqlZ6H" resolve="state" />
                  </node>
                  <node concept="Rm8GO" id="7uJhfkqlZif" role="3uHU7w">
                    <ref role="1Px2BO" node="1crbmp8Of6p" resolve="AbstractInstaller.State" />
                    <ref role="Rm8GQ" node="SERxxViwH9" resolve="NOT_ENABLED" />
                  </node>
                </node>
                <node concept="10Nm6u" id="7uJhfkqlZ7n" role="3K4E3e" />
                <node concept="2OqwBi" id="7uJhfkqlZiQ" role="3K4GZi">
                  <node concept="37vLTw" id="7uJhfkqlZil" role="2Oq$k0">
                    <ref role="3cqZAo" node="7uJhfkqlZ6S" resolve="installer" />
                  </node>
                  <node concept="liA8E" id="7uJhfkqlZiR" role="2OqNvi">
                    <ref role="37wK5l" node="71_7HOKWg9n" resolve="getActionTooltip" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="fZ9ka7YMG8">
    <property role="TrG5h" value="MergeDriverPacker" />
    <property role="1sVAO0" value="true" />
    <node concept="3Tm1VV" id="fZ9ka7YMG9" role="1B3o_S" />
    <node concept="Wx3nA" id="7yiwGpnLbjh" role="jymVt">
      <property role="TrG5h" value="mpsLibJars" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="7yiwGpnLbji" role="1B3o_S" />
      <node concept="2YIFZM" id="3R9KYLtnF7X" role="33vP2m">
        <ref role="1Pybhc" to="33ny:~Arrays" resolve="Arrays" />
        <ref role="37wK5l" to="33ny:~Arrays.asList(java.lang.Object...)" resolve="asList" />
        <node concept="Xl_RD" id="3R9KYLtnF86" role="37wK5m">
          <property role="Xl_RC" value="mps-closures.jar" />
        </node>
        <node concept="Xl_RD" id="3R9KYLtnF87" role="37wK5m">
          <property role="Xl_RC" value="mps-collections.jar" />
        </node>
        <node concept="Xl_RD" id="3R9KYLtnF88" role="37wK5m">
          <property role="Xl_RC" value="mps-tuples.jar" />
        </node>
        <node concept="Xl_RD" id="7yiwGpnLbjM" role="37wK5m">
          <property role="Xl_RC" value="mps-core.jar" />
        </node>
        <node concept="Xl_RD" id="2L8_aI3fwXq" role="37wK5m">
          <property role="Xl_RC" value="mps-openapi.jar" />
        </node>
        <node concept="Xl_RD" id="6_pApG61tOl" role="37wK5m">
          <property role="Xl_RC" value="mps-references.jar" />
        </node>
        <node concept="Xl_RD" id="28R2LzlP213" role="37wK5m">
          <property role="Xl_RC" value="mps-behavior-api.jar" />
        </node>
        <node concept="Xl_RD" id="28R2LzlP4Yu" role="37wK5m">
          <property role="Xl_RC" value="mps-behavior-runtime.jar" />
        </node>
        <node concept="Xl_RD" id="45CTGXmyx16" role="37wK5m">
          <property role="Xl_RC" value="mps-annotations.jar" />
        </node>
        <node concept="Xl_RD" id="XRbnwf5bbV" role="37wK5m">
          <property role="Xl_RC" value="mps-persistence.jar" />
        </node>
        <node concept="Xl_RD" id="7q5OfCw3ADb" role="37wK5m">
          <property role="Xl_RC" value="mps-constraints-runtime.jar" />
        </node>
        <node concept="Xl_RD" id="6Nt1OLrCUq4" role="37wK5m">
          <property role="Xl_RC" value="mps-context.jar" />
        </node>
        <node concept="Xl_RD" id="6Nt1OLrCNYJ" role="37wK5m">
          <property role="Xl_RC" value="mps-problem.jar" />
        </node>
        <node concept="Xl_RD" id="6Nt1OLrCYO4" role="37wK5m">
          <property role="Xl_RC" value="mps-messages-for-legacy-constraints.jar" />
        </node>
        <node concept="Xl_RD" id="5O4Q2W5AAH3" role="37wK5m">
          <property role="Xl_RC" value="trove.jar" />
        </node>
      </node>
      <node concept="A3Dl8" id="7yiwGpnLbjo" role="1tU5fm">
        <node concept="17QB3L" id="7yiwGpnLbju" role="A3Ik2" />
      </node>
      <node concept="z59LJ" id="4DCaYFmH2h4" role="lGtFl">
        <node concept="1PaTwC" id="1E1X3WHsD_M" role="1Vez_I">
          <node concept="3oM_SD" id="1E1X3WHsD_N" role="1PaTwD">
            <property role="3oM_SC" value="this" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_O" role="1PaTwD">
            <property role="3oM_SC" value="is" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_P" role="1PaTwD">
            <property role="3oM_SC" value="essentially" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_Q" role="1PaTwD">
            <property role="3oM_SC" value="the" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_R" role="1PaTwD">
            <property role="3oM_SC" value="list" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_S" role="1PaTwD">
            <property role="3oM_SC" value="of" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_T" role="1PaTwD">
            <property role="3oM_SC" value="jars" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_U" role="1PaTwD">
            <property role="3oM_SC" value="identical" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_V" role="1PaTwD">
            <property role="3oM_SC" value="to" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_W" role="1PaTwD">
            <property role="3oM_SC" value="that" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_X" role="1PaTwD">
            <property role="3oM_SC" value="in" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_Y" role="1PaTwD">
            <property role="3oM_SC" value="bootstrap:mps-core" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsD_Z" role="1PaTwD">
            <property role="3oM_SC" value="&amp;" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA0" role="1PaTwD">
            <property role="3oM_SC" value="some" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA1" role="1PaTwD">
            <property role="3oM_SC" value="of" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA2" role="1PaTwD">
            <property role="3oM_SC" value="bootstrap:aspects-feedback" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA3" role="1PaTwD">
            <property role="3oM_SC" value="artifacts" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA4" role="1PaTwD">
            <property role="3oM_SC" value="in" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA5" role="1PaTwD">
            <property role="3oM_SC" value="IDEA" />
          </node>
          <node concept="3oM_SD" id="1E1X3WHsDA6" role="1PaTwD">
            <property role="3oM_SC" value="project" />
          </node>
        </node>
      </node>
    </node>
    <node concept="Wx3nA" id="3PaWMnROBBl" role="jymVt">
      <property role="TrG5h" value="mpsAddJars" />
      <node concept="3Tmbuc" id="7cEItjJEKqa" role="1B3o_S" />
      <node concept="A3Dl8" id="3PaWMnROBBo" role="1tU5fm">
        <node concept="17QB3L" id="3PaWMnROBBq" role="A3Ik2" />
      </node>
      <node concept="2YIFZM" id="3PaWMnROBBt" role="33vP2m">
        <ref role="1Pybhc" to="33ny:~Arrays" resolve="Arrays" />
        <ref role="37wK5l" to="33ny:~Arrays.asList(java.lang.Object...)" resolve="asList" />
        <node concept="3cpWs3" id="10txAzIcfnU" role="37wK5m">
          <node concept="Xl_RD" id="3PaWMnROBBC" role="3uHU7w">
            <property role="Xl_RC" value="java-diff-utils-4.15.jar" />
          </node>
          <node concept="3cpWs3" id="10txAzIcHVa" role="3uHU7B">
            <node concept="Xl_RD" id="10txAzIcJn1" role="3uHU7B">
              <property role="Xl_RC" value="ext" />
            </node>
            <node concept="10M0yZ" id="19ElvrpZnof" role="3uHU7w">
              <ref role="1PxDUh" to="guwi:~File" resolve="File" />
              <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
            </node>
          </node>
        </node>
      </node>
    </node>
    <node concept="Wx3nA" id="7yiwGpnLbjN" role="jymVt">
      <property role="TrG5h" value="ideaLibJars" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="7yiwGpnLbjO" role="1B3o_S" />
      <node concept="A3Dl8" id="7yiwGpnLbjW" role="1tU5fm">
        <node concept="17QB3L" id="7yiwGpnLbjX" role="A3Ik2" />
      </node>
      <node concept="2YIFZM" id="3R9KYLtnFc6" role="33vP2m">
        <ref role="37wK5l" to="33ny:~Arrays.asList(java.lang.Object...)" resolve="asList" />
        <ref role="1Pybhc" to="33ny:~Arrays" resolve="Arrays" />
        <node concept="Xl_RD" id="VazYWZvLD9" role="37wK5m">
          <property role="Xl_RC" value="util-8.jar" />
        </node>
        <node concept="Xl_RD" id="3R9KYLtnFc7" role="37wK5m">
          <property role="Xl_RC" value="util.jar" />
        </node>
        <node concept="Xl_RD" id="1F3o3YDi85g" role="37wK5m">
          <property role="Xl_RC" value="util_rt.jar" />
        </node>
        <node concept="Xl_RD" id="3R9KYLtnFca" role="37wK5m">
          <property role="Xl_RC" value="intellij.libraries.jetbrains.annotations.jar" />
        </node>
      </node>
    </node>
    <node concept="Wx3nA" id="fZ9ka7YMHY" role="jymVt">
      <property role="TrG5h" value="MERGEDRIVER_PATH" />
      <property role="3TUv4t" value="true" />
      <node concept="3Tm6S6" id="fZ9ka7YMHZ" role="1B3o_S" />
      <node concept="17QB3L" id="fZ9ka7YMI1" role="1tU5fm" />
      <node concept="Xl_RD" id="fZ9ka7YMIf" role="33vP2m">
        <property role="Xl_RC" value="mergedriver" />
      </node>
    </node>
    <node concept="2tJIrI" id="GCT71rAwza" role="jymVt" />
    <node concept="3clFbW" id="fZ9ka7YMGa" role="jymVt">
      <node concept="3cqZAl" id="fZ9ka7YMGb" role="3clF45" />
      <node concept="3clFbS" id="fZ9ka7YMGd" role="3clF47" />
      <node concept="3Tmbuc" id="GCT71rAzeN" role="1B3o_S" />
    </node>
    <node concept="2tJIrI" id="GCT71rAzia" role="jymVt" />
    <node concept="3clFb_" id="7cEItjJE$1J" role="jymVt">
      <property role="TrG5h" value="getPath" />
      <property role="DiZV1" value="false" />
      <node concept="17QB3L" id="fZ9ka7YMHK" role="3clF45" />
      <node concept="3clFbS" id="fZ9ka7YMHM" role="3clF47">
        <node concept="3clFbF" id="fZ9ka7YMHN" role="3cqZAp">
          <node concept="3cpWs3" id="fZ9ka7YMHO" role="3clFbG">
            <node concept="3cpWs3" id="fZ9ka7YMHP" role="3uHU7B">
              <node concept="2YIFZM" id="fZ9ka7YMHQ" role="3uHU7B">
                <ref role="37wK5l" to="bd8o:~PathManager.getConfigPath()" resolve="getConfigPath" />
                <ref role="1Pybhc" to="bd8o:~PathManager" resolve="PathManager" />
              </node>
              <node concept="10M0yZ" id="fZ9ka7YMHR" role="3uHU7w">
                <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                <ref role="1PxDUh" to="guwi:~File" resolve="File" />
              </node>
            </node>
            <node concept="37vLTw" id="2BHiRxeorG$" role="3uHU7w">
              <ref role="3cqZAo" node="fZ9ka7YMHY" resolve="MERGEDRIVER_PATH" />
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="fZ9ka7YMHL" role="1B3o_S" />
    </node>
    <node concept="2tJIrI" id="GCT71rAAN7" role="jymVt" />
    <node concept="3clFb_" id="7cEItjJE$1Q" role="jymVt">
      <property role="TrG5h" value="getFile" />
      <property role="DiZV1" value="false" />
      <node concept="3uibUv" id="fZ9ka7YMKs" role="3clF45">
        <ref role="3uigEE" to="guwi:~File" resolve="File" />
      </node>
      <node concept="3clFbS" id="fZ9ka7YMKu" role="3clF47">
        <node concept="3clFbF" id="fZ9ka7YMKv" role="3cqZAp">
          <node concept="2ShNRf" id="fZ9ka7YMKw" role="3clFbG">
            <node concept="1pGfFk" id="fZ9ka7YMKx" role="2ShVmc">
              <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.lang.String)" resolve="File" />
              <node concept="1rXfSq" id="4hiugqyzcy1" role="37wK5m">
                <ref role="37wK5l" node="7cEItjJE$1J" resolve="getPath" />
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="fZ9ka7YMKt" role="1B3o_S" />
    </node>
    <node concept="2tJIrI" id="GCT71rACGF" role="jymVt" />
    <node concept="3clFb_" id="7cEItjJE$21" role="jymVt">
      <property role="TrG5h" value="pack" />
      <property role="DiZV1" value="false" />
      <node concept="3cqZAl" id="fZ9ka7YMGn" role="3clF45" />
      <node concept="3clFbS" id="fZ9ka7YMGo" role="3clF47">
        <node concept="3clFbF" id="4rwBlQ4TpvX" role="3cqZAp">
          <node concept="2YIFZM" id="3BgDQ5Ur4fr" role="3clFbG">
            <ref role="1Pybhc" to="3a50:~ThreadUtils" resolve="ThreadUtils" />
            <ref role="37wK5l" to="3a50:~ThreadUtils.runInUIThreadAndWait(java.lang.Runnable)" resolve="runInUIThreadAndWait" />
            <node concept="2ShNRf" id="3BgDQ5Ur4fs" role="37wK5m">
              <node concept="YeOm9" id="3BgDQ5Ur4ft" role="2ShVmc">
                <node concept="1Y3b0j" id="3BgDQ5Ur4fu" role="YeSDq">
                  <property role="2bfB8j" value="true" />
                  <ref role="1Y3XeK" to="wyt6:~Runnable" resolve="Runnable" />
                  <ref role="37wK5l" to="wyt6:~Object.&lt;init&gt;()" resolve="Object" />
                  <node concept="3Tm1VV" id="3BgDQ5Ur4fv" role="1B3o_S" />
                  <node concept="3clFb_" id="3BgDQ5Ur4fw" role="jymVt">
                    <property role="1EzhhJ" value="false" />
                    <property role="TrG5h" value="run" />
                    <property role="DiZV1" value="false" />
                    <node concept="3Tm1VV" id="3BgDQ5Ur4fx" role="1B3o_S" />
                    <node concept="3cqZAl" id="3BgDQ5Ur4fy" role="3clF45" />
                    <node concept="3clFbS" id="3BgDQ5Ur4fz" role="3clF47">
                      <node concept="3clFbF" id="3BgDQ5Ur4f$" role="3cqZAp">
                        <node concept="2OqwBi" id="3BgDQ5Ur4f_" role="3clFbG">
                          <node concept="liA8E" id="3BgDQ5Ur4fA" role="2OqNvi">
                            <ref role="37wK5l" to="xygl:~ProgressManager.run(com.intellij.openapi.progress.Task)" resolve="run" />
                            <node concept="2ShNRf" id="3BgDQ5Ur4fB" role="37wK5m">
                              <node concept="YeOm9" id="3BgDQ5Ur4fC" role="2ShVmc">
                                <node concept="1Y3b0j" id="3BgDQ5Ur4fD" role="YeSDq">
                                  <property role="2bfB8j" value="true" />
                                  <ref role="1Y3XeK" to="xygl:~Task$Modal" resolve="Task.Modal" />
                                  <ref role="37wK5l" to="xygl:~Task$Modal.&lt;init&gt;(com.intellij.openapi.project.Project,java.lang.String,boolean)" resolve="Task.Modal" />
                                  <node concept="37vLTw" id="3BgDQ5Ur4fE" role="37wK5m">
                                    <ref role="3cqZAo" node="3BDaqFKi1sO" resolve="project" />
                                  </node>
                                  <node concept="Xl_RD" id="3BgDQ5Ur4fF" role="37wK5m">
                                    <property role="Xl_RC" value="Installing" />
                                  </node>
                                  <node concept="3Tm1VV" id="3BgDQ5Ur4fG" role="1B3o_S" />
                                  <node concept="3clFb_" id="3BgDQ5Ur4fH" role="jymVt">
                                    <property role="1EzhhJ" value="false" />
                                    <property role="TrG5h" value="run" />
                                    <property role="DiZV1" value="false" />
                                    <node concept="3Tm1VV" id="3BgDQ5Ur4fI" role="1B3o_S" />
                                    <node concept="3cqZAl" id="3BgDQ5Ur4fJ" role="3clF45" />
                                    <node concept="37vLTG" id="3BgDQ5Ur4fK" role="3clF46">
                                      <property role="TrG5h" value="indicator" />
                                      <node concept="3uibUv" id="3BgDQ5Ur4fL" role="1tU5fm">
                                        <ref role="3uigEE" to="xygl:~ProgressIndicator" resolve="ProgressIndicator" />
                                      </node>
                                      <node concept="2AHcQZ" id="3BgDQ5Ur4fM" role="2AJF6D">
                                        <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                                      </node>
                                    </node>
                                    <node concept="3clFbS" id="3BgDQ5Ur4fN" role="3clF47">
                                      <node concept="3cpWs8" id="3BgDQ5Ur4fO" role="3cqZAp">
                                        <node concept="3cpWsn" id="3BgDQ5Ur4fP" role="3cpWs9">
                                          <property role="TrG5h" value="monitor" />
                                          <node concept="3uibUv" id="3BgDQ5Ur4fQ" role="1tU5fm">
                                            <ref role="3uigEE" to="yyf4:~ProgressMonitor" resolve="ProgressMonitor" />
                                          </node>
                                          <node concept="2ShNRf" id="3BgDQ5Ur4fR" role="33vP2m">
                                            <node concept="1pGfFk" id="3BgDQ5Ur4fS" role="2ShVmc">
                                              <ref role="37wK5l" to="mk8z:~ProgressMonitorAdapter.&lt;init&gt;(com.intellij.openapi.progress.ProgressIndicator)" resolve="ProgressMonitorAdapter" />
                                              <node concept="37vLTw" id="3BgDQ5Ur4fT" role="37wK5m">
                                                <ref role="3cqZAo" node="3BgDQ5Ur4fK" resolve="indicator" />
                                              </node>
                                            </node>
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4fU" role="3cqZAp">
                                        <node concept="2OqwBi" id="3BgDQ5Ur4fV" role="3clFbG">
                                          <node concept="liA8E" id="3BgDQ5Ur4fW" role="2OqNvi">
                                            <ref role="37wK5l" to="yyf4:~ProgressMonitor.start(java.lang.String,int)" resolve="start" />
                                            <node concept="Xl_RD" id="3BgDQ5Ur4fX" role="37wK5m">
                                              <property role="Xl_RC" value="Installing vcs add-ons" />
                                            </node>
                                            <node concept="3cmrfG" id="3BgDQ5Ur4fY" role="37wK5m">
                                              <property role="3cmrfH" value="4" />
                                            </node>
                                          </node>
                                          <node concept="37vLTw" id="3BgDQ5Ur4fZ" role="2Oq$k0">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4fP" resolve="monitor" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4g0" role="3cqZAp">
                                        <node concept="2OqwBi" id="3BgDQ5Ur4g1" role="3clFbG">
                                          <node concept="liA8E" id="3BgDQ5Ur4g2" role="2OqNvi">
                                            <ref role="37wK5l" to="yyf4:~ProgressMonitor.step(java.lang.String)" resolve="step" />
                                            <node concept="Xl_RD" id="3BgDQ5Ur4g3" role="37wK5m">
                                              <property role="Xl_RC" value="Deleting old files" />
                                            </node>
                                          </node>
                                          <node concept="37vLTw" id="3BgDQ5Ur4g4" role="2Oq$k0">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4fP" resolve="monitor" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3cpWs8" id="3BgDQ5Ur4g5" role="3cqZAp">
                                        <node concept="3cpWsn" id="3BgDQ5Ur4g6" role="3cpWs9">
                                          <property role="TrG5h" value="tmpDir" />
                                          <node concept="3uibUv" id="3BgDQ5Ur4g7" role="1tU5fm">
                                            <ref role="3uigEE" to="guwi:~File" resolve="File" />
                                          </node>
                                          <node concept="2YIFZM" id="3BgDQ5Ur4g8" role="33vP2m">
                                            <ref role="37wK5l" to="18ew:~FileUtil.createTmpDir()" resolve="createTmpDir" />
                                            <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4g9" role="3cqZAp">
                                        <node concept="2YIFZM" id="3BgDQ5Ur4ga" role="3clFbG">
                                          <ref role="37wK5l" to="18ew:~FileUtil.delete(java.io.File)" resolve="delete" />
                                          <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                                          <node concept="1rXfSq" id="4hiugqyyUaw" role="37wK5m">
                                            <ref role="37wK5l" node="7cEItjJE$1Q" resolve="getFile" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbH" id="3BgDQ5Ur4gc" role="3cqZAp" />
                                      <node concept="3cpWs8" id="3BgDQ5Ur4gd" role="3cqZAp">
                                        <node concept="3cpWsn" id="3BgDQ5Ur4ge" role="3cpWs9">
                                          <property role="TrG5h" value="classpath" />
                                          <node concept="A3Dl8" id="3BgDQ5Ur4gf" role="1tU5fm">
                                            <node concept="17QB3L" id="3BgDQ5Ur4gg" role="A3Ik2" />
                                          </node>
                                          <node concept="1rXfSq" id="4hiugqyzbU3" role="33vP2m">
                                            <ref role="37wK5l" node="7cEItjJE$3s" resolve="getClasspath" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4gz" role="3cqZAp">
                                        <node concept="2OqwBi" id="3BgDQ5Ur4g$" role="3clFbG">
                                          <node concept="liA8E" id="3BgDQ5Ur4g_" role="2OqNvi">
                                            <ref role="37wK5l" to="yyf4:~ProgressMonitor.step(java.lang.String)" resolve="step" />
                                            <node concept="Xl_RD" id="3BgDQ5Ur4gA" role="37wK5m">
                                              <property role="Xl_RC" value="Packing new merge driver" />
                                            </node>
                                          </node>
                                          <node concept="37vLTw" id="3BgDQ5Ur4gB" role="2Oq$k0">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4fP" resolve="monitor" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4gC" role="3cqZAp">
                                        <node concept="1rXfSq" id="4hiugqyzhIc" role="3clFbG">
                                          <ref role="37wK5l" node="7cEItjJE$2c" resolve="internalPack" />
                                          <node concept="37vLTw" id="GCT71rAfDl" role="37wK5m">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4ge" resolve="classpath" />
                                          </node>
                                          <node concept="37vLTw" id="3GM_nagTwI3" role="37wK5m">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4g6" resolve="tmpDir" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbH" id="3BgDQ5Ur4gH" role="3cqZAp" />
                                      <node concept="3clFbF" id="3BgDQ5Ur4ho" role="3cqZAp">
                                        <node concept="2OqwBi" id="3BgDQ5Ur4hp" role="3clFbG">
                                          <node concept="liA8E" id="3BgDQ5Ur4hq" role="2OqNvi">
                                            <ref role="37wK5l" to="yyf4:~ProgressMonitor.step(java.lang.String)" resolve="step" />
                                            <node concept="Xl_RD" id="3BgDQ5Ur4hr" role="37wK5m">
                                              <property role="Xl_RC" value="Installing merge driver" />
                                            </node>
                                          </node>
                                          <node concept="37vLTw" id="3BgDQ5Ur4hs" role="2Oq$k0">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4fP" resolve="monitor" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4ht" role="3cqZAp">
                                        <node concept="2YIFZM" id="3BgDQ5Ur4hu" role="3clFbG">
                                          <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                                          <ref role="37wK5l" to="18ew:~FileUtil.copyDir(java.io.File,java.io.File)" resolve="copyDir" />
                                          <node concept="37vLTw" id="3GM_nagT$VW" role="37wK5m">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4g6" resolve="tmpDir" />
                                          </node>
                                          <node concept="1rXfSq" id="4hiugqyzews" role="37wK5m">
                                            <ref role="37wK5l" node="7cEItjJE$1Q" resolve="getFile" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4hx" role="3cqZAp">
                                        <node concept="2OqwBi" id="3BgDQ5Ur4hy" role="3clFbG">
                                          <node concept="liA8E" id="3BgDQ5Ur4hz" role="2OqNvi">
                                            <ref role="37wK5l" to="yyf4:~ProgressMonitor.step(java.lang.String)" resolve="step" />
                                            <node concept="Xl_RD" id="3BgDQ5Ur4h$" role="37wK5m">
                                              <property role="Xl_RC" value="Deleting temporary files" />
                                            </node>
                                          </node>
                                          <node concept="37vLTw" id="3BgDQ5Ur4h_" role="2Oq$k0">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4fP" resolve="monitor" />
                                          </node>
                                        </node>
                                      </node>
                                      <node concept="3clFbF" id="3BgDQ5Ur4hA" role="3cqZAp">
                                        <node concept="2YIFZM" id="3BgDQ5Ur4hB" role="3clFbG">
                                          <ref role="37wK5l" to="18ew:~FileUtil.delete(java.io.File)" resolve="delete" />
                                          <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                                          <node concept="37vLTw" id="3GM_nagTx0D" role="37wK5m">
                                            <ref role="3cqZAo" node="3BgDQ5Ur4g6" resolve="tmpDir" />
                                          </node>
                                        </node>
                                      </node>
                                    </node>
                                  </node>
                                  <node concept="3clFbT" id="3BgDQ5Ur4hD" role="37wK5m">
                                    <property role="3clFbU" value="false" />
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                          <node concept="2YIFZM" id="3BgDQ5Ur4hE" role="2Oq$k0">
                            <ref role="37wK5l" to="xygl:~ProgressManager.getInstance()" resolve="getInstance" />
                            <ref role="1Pybhc" to="xygl:~ProgressManager" resolve="ProgressManager" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="fZ9ka7YMGp" role="1B3o_S" />
      <node concept="37vLTG" id="3BDaqFKi1sO" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="3BDaqFKi1sN" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
      </node>
    </node>
    <node concept="2tJIrI" id="GCT71rAjIM" role="jymVt" />
    <node concept="3clFb_" id="7cEItjJE$2c" role="jymVt">
      <property role="TrG5h" value="internalPack" />
      <property role="DiZV1" value="false" />
      <node concept="3cqZAl" id="1mOPdaeR17B" role="3clF45" />
      <node concept="37vLTG" id="1mOPdaeR17w" role="3clF46">
        <property role="TrG5h" value="classpathDirs" />
        <node concept="A3Dl8" id="1mOPdaeR17x" role="1tU5fm">
          <node concept="17QB3L" id="1mOPdaeR17y" role="A3Ik2" />
        </node>
      </node>
      <node concept="37vLTG" id="1mOPdaeR17I" role="3clF46">
        <property role="TrG5h" value="tmpDir" />
        <node concept="3uibUv" id="1mOPdaeR17K" role="1tU5fm">
          <ref role="3uigEE" to="guwi:~File" resolve="File" />
        </node>
      </node>
      <node concept="3clFbS" id="1mOPdaeR16I" role="3clF47">
        <node concept="2Gpval" id="1mOPdaeR16N" role="3cqZAp">
          <node concept="2GrKxI" id="1mOPdaeR16O" role="2Gsz3X">
            <property role="TrG5h" value="classpathDir" />
          </node>
          <node concept="37vLTw" id="2BHiRxgm$Ub" role="2GsD0m">
            <ref role="3cqZAo" node="1mOPdaeR17w" resolve="classpathDirs" />
          </node>
          <node concept="3clFbS" id="1mOPdaeR16Q" role="2LFqv$">
            <node concept="3cpWs8" id="1mOPdaeR16R" role="3cqZAp">
              <node concept="3cpWsn" id="1mOPdaeR16S" role="3cpWs9">
                <property role="TrG5h" value="file" />
                <node concept="3uibUv" id="1mOPdaeR16T" role="1tU5fm">
                  <ref role="3uigEE" to="guwi:~File" resolve="File" />
                </node>
                <node concept="2ShNRf" id="1mOPdaeR16U" role="33vP2m">
                  <node concept="1pGfFk" id="1mOPdaeR16V" role="2ShVmc">
                    <ref role="37wK5l" to="guwi:~File.&lt;init&gt;(java.lang.String)" resolve="File" />
                    <node concept="2GrUjf" id="1mOPdaeR16W" role="37wK5m">
                      <ref role="2Gs0qQ" node="1mOPdaeR16O" resolve="classpathDir" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="1mOPdaeR16X" role="3cqZAp">
              <node concept="3clFbS" id="1mOPdaeR16Y" role="3clFbx">
                <node concept="3clFbJ" id="1mOPdaeR2jS" role="3cqZAp">
                  <node concept="3clFbS" id="1mOPdaeR2jT" role="3clFbx">
                    <node concept="3clFbF" id="1mOPdaeR16Z" role="3cqZAp">
                      <node concept="2YIFZM" id="1mOPdaeR170" role="3clFbG">
                        <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                        <ref role="37wK5l" to="18ew:~FileUtil.copyDir(java.io.File,java.io.File)" resolve="copyDir" />
                        <node concept="37vLTw" id="3GM_nagTwBf" role="37wK5m">
                          <ref role="3cqZAo" node="1mOPdaeR16S" resolve="file" />
                        </node>
                        <node concept="37vLTw" id="2BHiRxgm94e" role="37wK5m">
                          <ref role="3cqZAo" node="1mOPdaeR17I" resolve="tmpDir" />
                        </node>
                      </node>
                    </node>
                  </node>
                  <node concept="2OqwBi" id="1mOPdaeR2kb" role="3clFbw">
                    <node concept="37vLTw" id="3GM_nagTz$k" role="2Oq$k0">
                      <ref role="3cqZAo" node="1mOPdaeR16S" resolve="file" />
                    </node>
                    <node concept="liA8E" id="1mOPdaeR2kg" role="2OqNvi">
                      <ref role="37wK5l" to="guwi:~File.isDirectory()" resolve="isDirectory" />
                    </node>
                  </node>
                  <node concept="9aQIb" id="1mOPdaeR2kh" role="9aQIa">
                    <node concept="3clFbS" id="1mOPdaeR2ki" role="9aQI4">
                      <node concept="3clFbF" id="1mOPdaeR2kj" role="3cqZAp">
                        <node concept="2YIFZM" id="1mOPdaeR2kl" role="3clFbG">
                          <ref role="37wK5l" to="18ew:~FileUtil.copyFile(java.io.File,java.io.File)" resolve="copyFile" />
                          <ref role="1Pybhc" to="18ew:~FileUtil" resolve="FileUtil" />
                          <node concept="37vLTw" id="3GM_nagTsCU" role="37wK5m">
                            <ref role="3cqZAo" node="1mOPdaeR16S" resolve="file" />
                          </node>
                          <node concept="37vLTw" id="2BHiRxglwar" role="37wK5m">
                            <ref role="3cqZAo" node="1mOPdaeR17I" resolve="tmpDir" />
                          </node>
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
              <node concept="2OqwBi" id="1mOPdaeR173" role="3clFbw">
                <node concept="37vLTw" id="3GM_nagT$iN" role="2Oq$k0">
                  <ref role="3cqZAo" node="1mOPdaeR16S" resolve="file" />
                </node>
                <node concept="liA8E" id="1mOPdaeR175" role="2OqNvi">
                  <ref role="37wK5l" to="guwi:~File.exists()" resolve="exists" />
                </node>
              </node>
              <node concept="9aQIb" id="1mOPdaeR176" role="9aQIa">
                <node concept="3clFbS" id="1mOPdaeR177" role="9aQI4">
                  <node concept="RRSsy" id="3jYQuSB37c_" role="3cqZAp">
                    <property role="RRSoG" value="gZ5fh_4/error" />
                    <node concept="3cpWs3" id="1mOPdaeR179" role="RRSoy">
                      <node concept="2GrUjf" id="1mOPdaeR17a" role="3uHU7w">
                        <ref role="2Gs0qQ" node="1mOPdaeR16O" resolve="classpathDir" />
                      </node>
                      <node concept="Xl_RD" id="1mOPdaeR17b" role="3uHU7B">
                        <property role="Xl_RC" value="couldn't find class path: " />
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="1mOPdaeR2jD" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="7cEItjJE$3d" role="jymVt">
      <property role="TrG5h" value="getVCSCorePluginPath" />
      <property role="DiZV1" value="false" />
      <property role="1EzhhJ" value="true" />
      <node concept="17QB3L" id="5drFrG61MpM" role="3clF45" />
      <node concept="3clFbS" id="5drFrG61MpN" role="3clF47" />
      <node concept="3Tmbuc" id="7cEItjJEHjx" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="7cEItjJE$3n" role="jymVt">
      <property role="1EzhhJ" value="true" />
      <property role="TrG5h" value="getMPSCorePath" />
      <property role="DiZV1" value="false" />
      <node concept="17QB3L" id="7cEItjJEB4C" role="3clF45" />
      <node concept="3clFbS" id="7cEItjJEtH5" role="3clF47" />
      <node concept="3Tmbuc" id="7cEItjJEYj$" role="1B3o_S" />
    </node>
    <node concept="3clFb_" id="pEM_QpSSmC" role="jymVt">
      <property role="1EzhhJ" value="true" />
      <property role="TrG5h" value="getVCSCoreFileName" />
      <node concept="3Tmbuc" id="pEM_QpSSmH" role="1B3o_S" />
      <node concept="3clFbS" id="pEM_QpSSmF" role="3clF47" />
      <node concept="17QB3L" id="pEM_QpSS_d" role="3clF45" />
    </node>
    <node concept="2tJIrI" id="GCT71r$TJj" role="jymVt" />
    <node concept="3clFb_" id="7cEItjJE$3s" role="jymVt">
      <property role="TrG5h" value="getClasspath" />
      <property role="DiZV1" value="false" />
      <node concept="2hMVRd" id="2CUenDktZlc" role="3clF45">
        <node concept="17QB3L" id="2CUenDktZld" role="2hN53Y" />
      </node>
      <node concept="3clFbS" id="2CUenDktZkm" role="3clF47">
        <node concept="3cpWs8" id="49nCEysY23E" role="3cqZAp">
          <node concept="3cpWsn" id="49nCEysY23F" role="3cpWs9">
            <property role="TrG5h" value="classpathItems" />
            <node concept="2hMVRd" id="49nCEysY23G" role="1tU5fm">
              <node concept="17QB3L" id="49nCEysY23I" role="2hN53Y" />
            </node>
            <node concept="2ShNRf" id="49nCEysY23K" role="33vP2m">
              <node concept="32HrFt" id="49nCEysY23M" role="2ShVmc">
                <node concept="17QB3L" id="49nCEysY23P" role="HW$YZ" />
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="GCT71r$HVc" role="3cqZAp" />
        <node concept="3SKdUt" id="$wIWWjtZ6j" role="3cqZAp">
          <node concept="1PaTwC" id="ATZLwXomug" role="1aUNEU">
            <node concept="3oM_SD" id="ATZLwXomuh" role="1PaTwD">
              <property role="3oM_SC" value="FIXME" />
            </node>
            <node concept="3oM_SD" id="ATZLwXomui" role="1PaTwD">
              <property role="3oM_SC" value="MergeDriverMain" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wPy" role="1PaTwD">
              <property role="3oM_SC" value="needs" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wPR" role="1PaTwD">
              <property role="3oM_SC" value="MPS" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wQo" role="1PaTwD">
              <property role="3oM_SC" value="up" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wQU" role="1PaTwD">
              <property role="3oM_SC" value="to" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wRi" role="1PaTwD">
              <property role="3oM_SC" value="Platform.PERSISTENCE" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wSc" role="1PaTwD">
              <property role="3oM_SC" value="level." />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wU2" role="1PaTwD">
              <property role="3oM_SC" value="I" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wU$" role="1PaTwD">
              <property role="3oM_SC" value="don't" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wUW" role="1PaTwD">
              <property role="3oM_SC" value="like" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wVl" role="1PaTwD">
              <property role="3oM_SC" value="hardcoded" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wVU" role="1PaTwD">
              <property role="3oM_SC" value="list" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wWl" role="1PaTwD">
              <property role="3oM_SC" value="of" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wWL" role="1PaTwD">
              <property role="3oM_SC" value="jars" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wXJ" role="1PaTwD">
              <property role="3oM_SC" value="here," />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wYN" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="7b67nS4_x0z" role="3cqZAp">
          <node concept="1PaTwC" id="7b67nS4_x0e" role="1aUNEU">
            <node concept="3oM_SD" id="7b67nS4_x0d" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$d_" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$dP" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$dV" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$e2" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$el" role="1PaTwD">
              <property role="3oM_SC" value="could" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wZ5" role="1PaTwD">
              <property role="3oM_SC" value="we" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_wZI" role="1PaTwD">
              <property role="3oM_SC" value="build" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$fl" role="1PaTwD">
              <property role="3oM_SC" value="a" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$fv" role="1PaTwD">
              <property role="3oM_SC" value="single" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$fE" role="1PaTwD">
              <property role="3oM_SC" value="jar" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$gX" role="1PaTwD">
              <property role="3oM_SC" value="e.g." />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$hw" role="1PaTwD">
              <property role="3oM_SC" value="with" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$hT" role="1PaTwD">
              <property role="3oM_SC" value="Classpath:" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$iO" role="1PaTwD">
              <property role="3oM_SC" value="entry" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$jf" role="1PaTwD">
              <property role="3oM_SC" value="in" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$jw" role="1PaTwD">
              <property role="3oM_SC" value="MANIFEST.MF" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$kO" role="1PaTwD">
              <property role="3oM_SC" value="for" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$l7" role="1PaTwD">
              <property role="3oM_SC" value="various" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$lA" role="1PaTwD">
              <property role="3oM_SC" value="platform" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$m6" role="1PaTwD">
              <property role="3oM_SC" value="startup" />
            </node>
            <node concept="3oM_SD" id="7b67nS4_$mX" role="1PaTwD">
              <property role="3oM_SC" value="configurations" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="7b67nS4A0Na" role="3cqZAp">
          <node concept="1PaTwC" id="7b67nS4A0Nb" role="1aUNEU">
            <node concept="3oM_SD" id="7b67nS4A4ca" role="1PaTwD">
              <property role="3oM_SC" value=" " />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4cc" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4cf" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4cj" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7t8" role="1PaTwD">
              <property role="3oM_SC" value="E.g." />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4cu" role="1PaTwD">
              <property role="3oM_SC" value="may" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4c_" role="1PaTwD">
              <property role="3oM_SC" value="share" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4cH" role="1PaTwD">
              <property role="3oM_SC" value="PERSISTENCE" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4cQ" role="1PaTwD">
              <property role="3oM_SC" value="cp" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4d0" role="1PaTwD">
              <property role="3oM_SC" value="with" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4db" role="1PaTwD">
              <property role="3oM_SC" value="&lt;copyModels&gt;" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4ef" role="1PaTwD">
              <property role="3oM_SC" value="task." />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4es" role="1PaTwD">
              <property role="3oM_SC" value="Alternatively," />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4eE" role="1PaTwD">
              <property role="3oM_SC" value="may" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4eT" role="1PaTwD">
              <property role="3oM_SC" value="switch" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4f9" role="1PaTwD">
              <property role="3oM_SC" value="MergeDriverMain" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4fq" role="1PaTwD">
              <property role="3oM_SC" value="to" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4fG" role="1PaTwD">
              <property role="3oM_SC" value="use" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A4fZ" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
          </node>
        </node>
        <node concept="3SKdUt" id="7b67nS4A4gD" role="3cqZAp">
          <node concept="1PaTwC" id="7b67nS4A4gk" role="1aUNEU">
            <node concept="3oM_SD" id="7b67nS4A4gj" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7qm" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7rz" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7rB" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7rG" role="1PaTwD">
              <property role="3oM_SC" value="" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7rX" role="1PaTwD">
              <property role="3oM_SC" value="MpsEnvironment" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7tB" role="1PaTwD">
              <property role="3oM_SC" value="(more" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7ug" role="1PaTwD">
              <property role="3oM_SC" value="than" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7up" role="1PaTwD">
              <property role="3oM_SC" value="just" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7uT" role="1PaTwD">
              <property role="3oM_SC" value="PERSISTENCE" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7wh" role="1PaTwD">
              <property role="3oM_SC" value="level," />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7wC" role="1PaTwD">
              <property role="3oM_SC" value="indeed)" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7xm" role="1PaTwD">
              <property role="3oM_SC" value="to" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7x$" role="1PaTwD">
              <property role="3oM_SC" value="share" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7xN" role="1PaTwD">
              <property role="3oM_SC" value="with" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7y3" role="1PaTwD">
              <property role="3oM_SC" value="&lt;generate&gt;" />
            </node>
            <node concept="3oM_SD" id="7b67nS4A7yM" role="1PaTwD">
              <property role="3oM_SC" value="task?" />
            </node>
          </node>
        </node>
        <node concept="3cpWs8" id="1DEOIxKIXxV" role="3cqZAp">
          <node concept="3cpWsn" id="1DEOIxKIXxW" role="3cpWs9">
            <property role="TrG5h" value="mpsCorePath" />
            <node concept="17QB3L" id="1DEOIxKIXxX" role="1tU5fm" />
            <node concept="1rXfSq" id="4hiugqyyYkQ" role="33vP2m">
              <ref role="37wK5l" node="7cEItjJE$3n" resolve="getMPSCorePath" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="7yiwGpnLbkL" role="3cqZAp">
          <node concept="2OqwBi" id="7yiwGpnLbl3" role="3clFbG">
            <node concept="37vLTw" id="3GM_nagTwl$" role="2Oq$k0">
              <ref role="3cqZAo" node="49nCEysY23F" resolve="classpathItems" />
            </node>
            <node concept="X8dFx" id="7yiwGpnLbl8" role="2OqNvi">
              <node concept="2OqwBi" id="7yiwGpnLblr" role="25WWJ7">
                <node concept="37vLTw" id="2BHiRxeoq9e" role="2Oq$k0">
                  <ref role="3cqZAo" node="7yiwGpnLbjh" resolve="mpsLibJars" />
                </node>
                <node concept="3$u5V9" id="7yiwGpnLblx" role="2OqNvi">
                  <node concept="1bVj0M" id="7yiwGpnLbly" role="23t8la">
                    <node concept="3clFbS" id="7yiwGpnLblz" role="1bW5cS">
                      <node concept="3clFbF" id="7yiwGpnLblA" role="3cqZAp">
                        <node concept="3cpWs3" id="7yiwGpnLbnq" role="3clFbG">
                          <node concept="37vLTw" id="2BHiRxglu$3" role="3uHU7w">
                            <ref role="3cqZAo" node="5W7E4fV0XTw" resolve="it" />
                          </node>
                          <node concept="3cpWs3" id="7yiwGpnLbmc" role="3uHU7B">
                            <node concept="37vLTw" id="3GM_nagTt9q" role="3uHU7B">
                              <ref role="3cqZAo" node="1DEOIxKIXxW" resolve="mpsCorePath" />
                            </node>
                            <node concept="10M0yZ" id="7yiwGpnLbn9" role="3uHU7w">
                              <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                              <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="gl6BB" id="5W7E4fV0XTw" role="1bW2Oz">
                      <property role="TrG5h" value="it" />
                      <node concept="2jxLKc" id="5W7E4fV0XTx" role="1tU5fm" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="3PaWMnROBBF" role="3cqZAp">
          <node concept="2OqwBi" id="3PaWMnROBBG" role="3clFbG">
            <node concept="37vLTw" id="3GM_nagTBEd" role="2Oq$k0">
              <ref role="3cqZAo" node="49nCEysY23F" resolve="classpathItems" />
            </node>
            <node concept="X8dFx" id="3PaWMnROBBI" role="2OqNvi">
              <node concept="2OqwBi" id="3PaWMnROBBJ" role="25WWJ7">
                <node concept="37vLTw" id="2BHiRxeok$Q" role="2Oq$k0">
                  <ref role="3cqZAo" node="3PaWMnROBBl" resolve="mpsAddJars" />
                </node>
                <node concept="3$u5V9" id="3PaWMnROBBK" role="2OqNvi">
                  <node concept="1bVj0M" id="3PaWMnROBBL" role="23t8la">
                    <node concept="3clFbS" id="3PaWMnROBBM" role="1bW5cS">
                      <node concept="3clFbF" id="3PaWMnROBBN" role="3cqZAp">
                        <node concept="3cpWs3" id="3PaWMnROBBO" role="3clFbG">
                          <node concept="37vLTw" id="2BHiRxgheoj" role="3uHU7w">
                            <ref role="3cqZAo" node="5W7E4fV0XTy" resolve="it" />
                          </node>
                          <node concept="3cpWs3" id="3PaWMnROBBQ" role="3uHU7B">
                            <node concept="37vLTw" id="3GM_nagTsQF" role="3uHU7B">
                              <ref role="3cqZAo" node="1DEOIxKIXxW" resolve="mpsCorePath" />
                            </node>
                            <node concept="10M0yZ" id="3PaWMnROBBS" role="3uHU7w">
                              <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                              <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                            </node>
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="gl6BB" id="5W7E4fV0XTy" role="1bW2Oz">
                      <property role="TrG5h" value="it" />
                      <node concept="2jxLKc" id="5W7E4fV0XTz" role="1tU5fm" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="GCT71r_lXr" role="3cqZAp" />
        <node concept="3clFbF" id="5drFrG61Mqb" role="3cqZAp">
          <node concept="2OqwBi" id="5drFrG61Mqr" role="3clFbG">
            <node concept="37vLTw" id="3GM_nagTyOn" role="2Oq$k0">
              <ref role="3cqZAo" node="49nCEysY23F" resolve="classpathItems" />
            </node>
            <node concept="TSZUe" id="5drFrG61Mqx" role="2OqNvi">
              <node concept="3cpWs3" id="11_6o7zKzzt" role="25WWJ7">
                <node concept="1rXfSq" id="4hiugqyz5mH" role="3uHU7w">
                  <ref role="37wK5l" node="pEM_QpSSmC" resolve="getVCSCoreFileName" />
                </node>
                <node concept="3cpWs3" id="11_6o7zKzzv" role="3uHU7B">
                  <node concept="3cpWs3" id="6kmsk4KDIYL" role="3uHU7B">
                    <node concept="Xl_RD" id="6kmsk4KDIYO" role="3uHU7w">
                      <property role="Xl_RC" value="lib" />
                    </node>
                    <node concept="3cpWs3" id="6kmsk4KDIYv" role="3uHU7B">
                      <node concept="1rXfSq" id="4hiugqyz1E1" role="3uHU7B">
                        <ref role="37wK5l" node="7cEItjJE$3d" resolve="getVCSCorePluginPath" />
                      </node>
                      <node concept="10M0yZ" id="6kmsk4KDIYy" role="3uHU7w">
                        <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                        <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                      </node>
                    </node>
                  </node>
                  <node concept="10M0yZ" id="11_6o7zKzzB" role="3uHU7w">
                    <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                    <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3clFbH" id="5drFrG61Ue9" role="3cqZAp" />
        <node concept="3cpWs8" id="GCT71r$Wm7" role="3cqZAp">
          <node concept="3cpWsn" id="GCT71r$Wm8" role="3cpWs9">
            <property role="TrG5h" value="ideaLibPath" />
            <property role="3TUv4t" value="true" />
            <node concept="17QB3L" id="GCT71r_kbM" role="1tU5fm" />
            <node concept="2YIFZM" id="GCT71r$Wm9" role="33vP2m">
              <ref role="1Pybhc" to="bd8o:~PathManager" resolve="PathManager" />
              <ref role="37wK5l" to="bd8o:~PathManager.getLibPath()" resolve="getLibPath" />
            </node>
          </node>
        </node>
        <node concept="3clFbF" id="7yiwGpnLbpd" role="3cqZAp">
          <node concept="2OqwBi" id="7yiwGpnLbpv" role="3clFbG">
            <node concept="37vLTw" id="3GM_nagT_vu" role="2Oq$k0">
              <ref role="3cqZAo" node="49nCEysY23F" resolve="classpathItems" />
            </node>
            <node concept="X8dFx" id="7yiwGpnLbp$" role="2OqNvi">
              <node concept="2OqwBi" id="7yiwGpnLbko" role="25WWJ7">
                <node concept="37vLTw" id="2BHiRxeoqqr" role="2Oq$k0">
                  <ref role="3cqZAo" node="7yiwGpnLbjN" resolve="ideaLibJars" />
                </node>
                <node concept="3$u5V9" id="7yiwGpnLbku" role="2OqNvi">
                  <node concept="1bVj0M" id="7yiwGpnLbkv" role="23t8la">
                    <node concept="3clFbS" id="7yiwGpnLbkw" role="1bW5cS">
                      <node concept="3clFbF" id="7yiwGpnLbkz" role="3cqZAp">
                        <node concept="3cpWs3" id="7yiwGpnLbk$" role="3clFbG">
                          <node concept="3cpWs3" id="7yiwGpnLbk_" role="3uHU7B">
                            <node concept="10M0yZ" id="7yiwGpnLbkB" role="3uHU7w">
                              <ref role="3cqZAo" to="guwi:~File.separator" resolve="separator" />
                              <ref role="1PxDUh" to="guwi:~File" resolve="File" />
                            </node>
                            <node concept="37vLTw" id="GCT71r$Wma" role="3uHU7B">
                              <ref role="3cqZAo" node="GCT71r$Wm8" resolve="ideaLibPath" />
                            </node>
                          </node>
                          <node concept="37vLTw" id="2BHiRxgm6eh" role="3uHU7w">
                            <ref role="3cqZAo" node="5W7E4fV0XT$" resolve="it" />
                          </node>
                        </node>
                      </node>
                    </node>
                    <node concept="gl6BB" id="5W7E4fV0XT$" role="1bW2Oz">
                      <property role="TrG5h" value="it" />
                      <node concept="2jxLKc" id="5W7E4fV0XT_" role="1tU5fm" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
        <node concept="3cpWs6" id="49nCEysY23R" role="3cqZAp">
          <node concept="37vLTw" id="3GM_nagTvMW" role="3cqZAk">
            <ref role="3cqZAo" node="49nCEysY23F" resolve="classpathItems" />
          </node>
        </node>
      </node>
      <node concept="3Tm6S6" id="GCT71r$PWj" role="1B3o_S" />
    </node>
    <node concept="2tJIrI" id="GCT71r_ue7" role="jymVt" />
    <node concept="2YIFZL" id="7cEItjJEuSx" role="jymVt">
      <property role="TrG5h" value="getInstance" />
      <node concept="3uibUv" id="7cEItjJEuSA" role="3clF45">
        <ref role="3uigEE" node="fZ9ka7YMG8" resolve="MergeDriverPacker" />
      </node>
      <node concept="3Tm1VV" id="7cEItjJEuSz" role="1B3o_S" />
      <node concept="3clFbS" id="7cEItjJEuS$" role="3clF47">
        <node concept="3cpWs6" id="7cEItjJEuSB" role="3cqZAp">
          <node concept="2OqwBi" id="GCT71rAmCL" role="3cqZAk">
            <node concept="2YIFZM" id="GCT71rAmvX" role="2Oq$k0">
              <ref role="37wK5l" to="bd8o:~ApplicationManager.getApplication()" resolve="getApplication" />
              <ref role="1Pybhc" to="bd8o:~ApplicationManager" resolve="ApplicationManager" />
            </node>
            <node concept="liA8E" id="GCT71rAmMD" role="2OqNvi">
              <ref role="37wK5l" to="1m72:~ComponentManager.getService(java.lang.Class)" resolve="getService" />
              <node concept="3VsKOn" id="GCT71rAns7" role="37wK5m">
                <ref role="3VsUkX" node="fZ9ka7YMG8" resolve="MergeDriverPacker" />
              </node>
            </node>
          </node>
        </node>
      </node>
    </node>
  </node>
  <node concept="312cEu" id="5NwFio4S_lA">
    <property role="3GE5qa" value="installers" />
    <property role="TrG5h" value="GitConfigUtilWrapped" />
    <node concept="2YIFZL" id="5NwFio4S_C3" role="jymVt">
      <property role="TrG5h" value="getValue" />
      <node concept="3clFbS" id="5NwFio4S_C4" role="3clF47">
        <node concept="3cpWs8" id="5NwFio4S_C5" role="3cqZAp">
          <node concept="3cpWsn" id="5NwFio4S_C6" role="3cpWs9">
            <property role="TrG5h" value="application" />
            <node concept="3uibUv" id="5NwFio4S_C7" role="1tU5fm">
              <ref role="3uigEE" to="bd8o:~Application" resolve="Application" />
            </node>
            <node concept="2YIFZM" id="5NwFio4S_C8" role="33vP2m">
              <ref role="1Pybhc" to="bd8o:~ApplicationManager" resolve="ApplicationManager" />
              <ref role="37wK5l" to="bd8o:~ApplicationManager.getApplication()" resolve="getApplication" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="5NwFio4S_C9" role="3cqZAp">
          <node concept="3clFbS" id="5NwFio4S_Ca" role="3clFbx">
            <node concept="3cpWs8" id="5NwFio4S_Cb" role="3cqZAp">
              <node concept="3cpWsn" id="5NwFio4S_Cc" role="3cpWs9">
                <property role="TrG5h" value="result" />
                <property role="3TUv4t" value="true" />
                <node concept="2ShNRf" id="1v1P0T12BHs" role="33vP2m">
                  <node concept="1pGfFk" id="1v1P0T12BD8" role="2ShVmc">
                    <ref role="37wK5l" to="18ew:~Reference.&lt;init&gt;()" resolve="Reference" />
                    <node concept="17QB3L" id="1v1P0T12BD9" role="1pMfVU" />
                  </node>
                </node>
                <node concept="3uibUv" id="1v1P0T12AiL" role="1tU5fm">
                  <ref role="3uigEE" to="18ew:~Reference" resolve="Reference" />
                  <node concept="17QB3L" id="1v1P0T12ATD" role="11_B2D" />
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="5NwFio4S_Ch" role="3cqZAp">
              <node concept="3cpWsn" id="5NwFio4S_Ci" role="3cpWs9">
                <property role="3TUv4t" value="true" />
                <property role="TrG5h" value="ex" />
                <node concept="2ShNRf" id="1v1P0T12_Ra" role="33vP2m">
                  <node concept="1pGfFk" id="1v1P0T12_Mr" role="2ShVmc">
                    <ref role="37wK5l" to="18ew:~Reference.&lt;init&gt;()" resolve="Reference" />
                    <node concept="3uibUv" id="1v1P0T12_Ms" role="1pMfVU">
                      <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                    </node>
                  </node>
                </node>
                <node concept="3uibUv" id="1v1P0T12$UU" role="1tU5fm">
                  <ref role="3uigEE" to="18ew:~Reference" resolve="Reference" />
                  <node concept="3uibUv" id="1v1P0T12_kX" role="11_B2D">
                    <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="5NwFio4S_Cn" role="3cqZAp">
              <node concept="3cpWsn" id="5NwFio4S_Co" role="3cpWs9">
                <property role="TrG5h" value="task" />
                <node concept="3uibUv" id="5NwFio4S_Cp" role="1tU5fm">
                  <ref role="3uigEE" to="xygl:~Task$Modal" resolve="Task.Modal" />
                </node>
                <node concept="2ShNRf" id="5NwFio4S_Cq" role="33vP2m">
                  <node concept="YeOm9" id="5NwFio4S_Cr" role="2ShVmc">
                    <node concept="1Y3b0j" id="5NwFio4S_Cs" role="YeSDq">
                      <property role="2bfB8j" value="true" />
                      <ref role="1Y3XeK" to="xygl:~Task$Modal" resolve="Task.Modal" />
                      <ref role="37wK5l" to="xygl:~Task$Modal.&lt;init&gt;(com.intellij.openapi.project.Project,java.lang.String,boolean)" resolve="Task.Modal" />
                      <node concept="37vLTw" id="5NwFio4S_Ct" role="37wK5m">
                        <ref role="3cqZAo" node="5NwFio4S_DB" resolve="project" />
                      </node>
                      <node concept="Xl_RD" id="5NwFio4S_Cu" role="37wK5m">
                        <property role="Xl_RC" value="Get Git Config Value" />
                      </node>
                      <node concept="3clFbT" id="5NwFio4S_Cv" role="37wK5m" />
                      <node concept="3Tm1VV" id="5NwFio4S_Cw" role="1B3o_S" />
                      <node concept="3clFb_" id="5NwFio4S_Cx" role="jymVt">
                        <property role="TrG5h" value="run" />
                        <node concept="3Tm1VV" id="5NwFio4S_Cy" role="1B3o_S" />
                        <node concept="3cqZAl" id="5NwFio4S_Cz" role="3clF45" />
                        <node concept="37vLTG" id="5NwFio4S_C$" role="3clF46">
                          <property role="TrG5h" value="p" />
                          <node concept="3uibUv" id="5NwFio4S_C_" role="1tU5fm">
                            <ref role="3uigEE" to="xygl:~ProgressIndicator" resolve="ProgressIndicator" />
                          </node>
                          <node concept="2AHcQZ" id="5NwFio4S_CA" role="2AJF6D">
                            <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                          </node>
                        </node>
                        <node concept="3clFbS" id="5NwFio4S_CB" role="3clF47">
                          <node concept="3J1_TO" id="5NwFio4S_CC" role="3cqZAp">
                            <node concept="3clFbS" id="5NwFio4S_CD" role="1zxBo7">
                              <node concept="3clFbF" id="5NwFio4S_CE" role="3cqZAp">
                                <node concept="2OqwBi" id="1v1P0T12Ct2" role="3clFbG">
                                  <node concept="37vLTw" id="5NwFio4S_CI" role="2Oq$k0">
                                    <ref role="3cqZAo" node="5NwFio4S_Cc" resolve="result" />
                                  </node>
                                  <node concept="liA8E" id="1v1P0T12C$9" role="2OqNvi">
                                    <ref role="37wK5l" to="18ew:~Reference.set(java.lang.Object)" resolve="set" />
                                    <node concept="2YIFZM" id="1v1P0T12CNv" role="37wK5m">
                                      <ref role="1Pybhc" to="dtmf:~GitConfigUtil" resolve="GitConfigUtil" />
                                      <ref role="37wK5l" to="dtmf:~GitConfigUtil.getValue(com.intellij.openapi.project.Project,com.intellij.openapi.vfs.VirtualFile,java.lang.String)" resolve="getValue" />
                                      <node concept="37vLTw" id="1v1P0T12CNw" role="37wK5m">
                                        <ref role="3cqZAo" node="5NwFio4S_DB" resolve="project" />
                                      </node>
                                      <node concept="37vLTw" id="1v1P0T12CNx" role="37wK5m">
                                        <ref role="3cqZAo" node="5NwFio4S_DD" resolve="root" />
                                      </node>
                                      <node concept="37vLTw" id="1v1P0T12CNy" role="37wK5m">
                                        <ref role="3cqZAo" node="5NwFio4S_DF" resolve="key" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                            <node concept="3uVAMA" id="5NwFio4S_CN" role="1zxBo5">
                              <node concept="XOnhg" id="5NwFio4S_CV" role="1zc67B">
                                <property role="3TUv4t" value="false" />
                                <property role="TrG5h" value="e" />
                                <node concept="nSUau" id="xvs04dIfLw" role="1tU5fm">
                                  <node concept="3uibUv" id="5NwFio4S_CW" role="nSUat">
                                    <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3clFbS" id="5NwFio4S_CO" role="1zc67A">
                                <node concept="3clFbF" id="5NwFio4S_CP" role="3cqZAp">
                                  <node concept="2OqwBi" id="1v1P0T12Dt4" role="3clFbG">
                                    <node concept="37vLTw" id="5NwFio4S_CU" role="2Oq$k0">
                                      <ref role="3cqZAo" node="5NwFio4S_Ci" resolve="ex" />
                                    </node>
                                    <node concept="liA8E" id="1v1P0T12DwA" role="2OqNvi">
                                      <ref role="37wK5l" to="18ew:~Reference.set(java.lang.Object)" resolve="set" />
                                      <node concept="37vLTw" id="1v1P0T12DZP" role="37wK5m">
                                        <ref role="3cqZAo" node="5NwFio4S_CV" resolve="e" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="2AHcQZ" id="5NwFio4S_CX" role="2AJF6D">
                          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="5NwFio4S_CY" role="3cqZAp">
              <node concept="2OqwBi" id="5NwFio4S_CZ" role="3clFbG">
                <node concept="2YIFZM" id="5NwFio4S_D0" role="2Oq$k0">
                  <ref role="1Pybhc" to="xygl:~ProgressManager" resolve="ProgressManager" />
                  <ref role="37wK5l" to="xygl:~ProgressManager.getInstance()" resolve="getInstance" />
                </node>
                <node concept="liA8E" id="5NwFio4S_D1" role="2OqNvi">
                  <ref role="37wK5l" to="xygl:~ProgressManager.run(com.intellij.openapi.progress.Task)" resolve="run" />
                  <node concept="37vLTw" id="5NwFio4S_D2" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_Co" resolve="task" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="5NwFio4S_D3" role="3cqZAp">
              <node concept="3clFbS" id="5NwFio4S_D4" role="3clFbx">
                <node concept="YS8fn" id="5NwFio4S_D5" role="3cqZAp">
                  <node concept="2OqwBi" id="1v1P0T12E$2" role="YScLw">
                    <node concept="37vLTw" id="5NwFio4S_D8" role="2Oq$k0">
                      <ref role="3cqZAo" node="5NwFio4S_Ci" resolve="ex" />
                    </node>
                    <node concept="liA8E" id="1v1P0T12EBJ" role="2OqNvi">
                      <ref role="37wK5l" to="18ew:~Reference.get()" resolve="get" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3y3z36" id="5NwFio4S_D9" role="3clFbw">
                <node concept="10Nm6u" id="5NwFio4S_Da" role="3uHU7w" />
                <node concept="2OqwBi" id="1v1P0T12Elo" role="3uHU7B">
                  <node concept="37vLTw" id="5NwFio4S_Dd" role="2Oq$k0">
                    <ref role="3cqZAo" node="5NwFio4S_Ci" resolve="ex" />
                  </node>
                  <node concept="liA8E" id="1v1P0T12Erc" role="2OqNvi">
                    <ref role="37wK5l" to="18ew:~Reference.get()" resolve="get" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs6" id="5NwFio4S_De" role="3cqZAp">
              <node concept="2OqwBi" id="1v1P0T12F0v" role="3cqZAk">
                <node concept="37vLTw" id="5NwFio4S_Dh" role="2Oq$k0">
                  <ref role="3cqZAo" node="5NwFio4S_Cc" resolve="result" />
                </node>
                <node concept="liA8E" id="1v1P0T12Fi1" role="2OqNvi">
                  <ref role="37wK5l" to="18ew:~Reference.get()" resolve="get" />
                </node>
              </node>
            </node>
          </node>
          <node concept="1Wc70l" id="5NwFio4S_Di" role="3clFbw">
            <node concept="3y3z36" id="5NwFio4S_Dj" role="3uHU7B">
              <node concept="37vLTw" id="5NwFio4S_Dk" role="3uHU7B">
                <ref role="3cqZAo" node="5NwFio4S_C6" resolve="application" />
              </node>
              <node concept="10Nm6u" id="5NwFio4S_Dl" role="3uHU7w" />
            </node>
            <node concept="2OqwBi" id="5qoUO7bbfDE" role="3uHU7w">
              <node concept="37vLTw" id="5qoUO7bbfDH" role="2Oq$k0">
                <ref role="3cqZAo" node="5NwFio4S_C6" resolve="application" />
              </node>
              <node concept="liA8E" id="5qoUO7bbfDI" role="2OqNvi">
                <ref role="37wK5l" to="bd8o:~Application.isDispatchThread()" resolve="isDispatchThread" />
              </node>
            </node>
          </node>
          <node concept="9aQIb" id="5NwFio4S_Du" role="9aQIa">
            <node concept="3clFbS" id="5NwFio4S_Dv" role="9aQI4">
              <node concept="3cpWs6" id="5NwFio4S_Dw" role="3cqZAp">
                <node concept="2YIFZM" id="5NwFio4S_Dx" role="3cqZAk">
                  <ref role="1Pybhc" to="dtmf:~GitConfigUtil" resolve="GitConfigUtil" />
                  <ref role="37wK5l" to="dtmf:~GitConfigUtil.getValue(com.intellij.openapi.project.Project,com.intellij.openapi.vfs.VirtualFile,java.lang.String)" resolve="getValue" />
                  <node concept="37vLTw" id="5NwFio4S_Dy" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_DB" resolve="project" />
                  </node>
                  <node concept="37vLTw" id="5NwFio4S_Dz" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_DD" resolve="root" />
                  </node>
                  <node concept="37vLTw" id="5NwFio4S_D$" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_DF" resolve="key" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="5NwFio4S_D_" role="1B3o_S" />
      <node concept="17QB3L" id="5NwFio4S_DA" role="3clF45" />
      <node concept="37vLTG" id="5NwFio4S_DB" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_DC" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWwRzD" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="5NwFio4S_DD" role="3clF46">
        <property role="TrG5h" value="root" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_DE" role="1tU5fm">
          <ref role="3uigEE" to="jlff:~VirtualFile" resolve="VirtualFile" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWxa9N" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="5NwFio4S_DF" role="3clF46">
        <property role="TrG5h" value="key" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_DG" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWxaSD" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="3uibUv" id="5NwFio4S_DH" role="Sfmx6">
        <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
      </node>
    </node>
    <node concept="2tJIrI" id="5NwFio4SBDh" role="jymVt" />
    <node concept="2YIFZL" id="5NwFio4S_DI" role="jymVt">
      <property role="TrG5h" value="setValue" />
      <node concept="3clFbS" id="5NwFio4S_DJ" role="3clF47">
        <node concept="3cpWs8" id="5NwFio4S_DK" role="3cqZAp">
          <node concept="3cpWsn" id="5NwFio4S_DL" role="3cpWs9">
            <property role="TrG5h" value="application" />
            <node concept="3uibUv" id="5NwFio4S_DM" role="1tU5fm">
              <ref role="3uigEE" to="bd8o:~Application" resolve="Application" />
            </node>
            <node concept="2YIFZM" id="5NwFio4S_DN" role="33vP2m">
              <ref role="1Pybhc" to="bd8o:~ApplicationManager" resolve="ApplicationManager" />
              <ref role="37wK5l" to="bd8o:~ApplicationManager.getApplication()" resolve="getApplication" />
            </node>
          </node>
        </node>
        <node concept="3clFbJ" id="5NwFio4S_DO" role="3cqZAp">
          <node concept="3clFbS" id="5NwFio4S_DP" role="3clFbx">
            <node concept="3cpWs8" id="1v1P0T11D1U" role="3cqZAp">
              <node concept="3cpWsn" id="1v1P0T11D1V" role="3cpWs9">
                <property role="TrG5h" value="ex" />
                <property role="3TUv4t" value="true" />
                <node concept="3uibUv" id="1v1P0T11D09" role="1tU5fm">
                  <ref role="3uigEE" to="18ew:~Reference" resolve="Reference" />
                  <node concept="3uibUv" id="1v1P0T11D0c" role="11_B2D">
                    <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                  </node>
                </node>
                <node concept="2ShNRf" id="1v1P0T11D1W" role="33vP2m">
                  <node concept="1pGfFk" id="1v1P0T11D1X" role="2ShVmc">
                    <ref role="37wK5l" to="18ew:~Reference.&lt;init&gt;()" resolve="Reference" />
                    <node concept="3uibUv" id="1v1P0T11D1Y" role="1pMfVU">
                      <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3cpWs8" id="5NwFio4S_DW" role="3cqZAp">
              <node concept="3cpWsn" id="5NwFio4S_DX" role="3cpWs9">
                <property role="TrG5h" value="task" />
                <node concept="3uibUv" id="5NwFio4S_DY" role="1tU5fm">
                  <ref role="3uigEE" to="xygl:~Task$Modal" resolve="Task.Modal" />
                </node>
                <node concept="2ShNRf" id="5NwFio4S_DZ" role="33vP2m">
                  <node concept="YeOm9" id="5NwFio4S_E0" role="2ShVmc">
                    <node concept="1Y3b0j" id="5NwFio4S_E1" role="YeSDq">
                      <property role="2bfB8j" value="true" />
                      <ref role="1Y3XeK" to="xygl:~Task$Modal" resolve="Task.Modal" />
                      <ref role="37wK5l" to="xygl:~Task$Modal.&lt;init&gt;(com.intellij.openapi.project.Project,java.lang.String,boolean)" resolve="Task.Modal" />
                      <node concept="37vLTw" id="5NwFio4S_E2" role="37wK5m">
                        <ref role="3cqZAo" node="5NwFio4S_F8" resolve="project" />
                      </node>
                      <node concept="Xl_RD" id="5NwFio4S_E3" role="37wK5m">
                        <property role="Xl_RC" value="Set Git Config Value" />
                      </node>
                      <node concept="3clFbT" id="5NwFio4S_E4" role="37wK5m" />
                      <node concept="3Tm1VV" id="5NwFio4S_E5" role="1B3o_S" />
                      <node concept="3clFb_" id="5NwFio4S_E6" role="jymVt">
                        <property role="TrG5h" value="run" />
                        <node concept="3Tm1VV" id="5NwFio4S_E7" role="1B3o_S" />
                        <node concept="3cqZAl" id="5NwFio4S_E8" role="3clF45" />
                        <node concept="37vLTG" id="5NwFio4S_E9" role="3clF46">
                          <property role="TrG5h" value="p" />
                          <node concept="3uibUv" id="5NwFio4S_Ea" role="1tU5fm">
                            <ref role="3uigEE" to="xygl:~ProgressIndicator" resolve="ProgressIndicator" />
                          </node>
                          <node concept="2AHcQZ" id="5NwFio4S_Eb" role="2AJF6D">
                            <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
                          </node>
                        </node>
                        <node concept="3clFbS" id="5NwFio4S_Ec" role="3clF47">
                          <node concept="3J1_TO" id="5NwFio4S_Ed" role="3cqZAp">
                            <node concept="3clFbS" id="5NwFio4S_Ee" role="1zxBo7">
                              <node concept="3clFbF" id="5NwFio4S_Ef" role="3cqZAp">
                                <node concept="2YIFZM" id="5NwFio4S_Eg" role="3clFbG">
                                  <ref role="1Pybhc" to="dtmf:~GitConfigUtil" resolve="GitConfigUtil" />
                                  <ref role="37wK5l" to="dtmf:~GitConfigUtil.setValue(com.intellij.openapi.project.Project,com.intellij.openapi.vfs.VirtualFile,java.lang.String,java.lang.String,java.lang.String...)" resolve="setValue" />
                                  <node concept="37vLTw" id="5NwFio4S_Eh" role="37wK5m">
                                    <ref role="3cqZAo" node="5NwFio4S_F8" resolve="project" />
                                  </node>
                                  <node concept="37vLTw" id="5NwFio4S_Ei" role="37wK5m">
                                    <ref role="3cqZAo" node="5NwFio4S_Fa" resolve="root" />
                                  </node>
                                  <node concept="37vLTw" id="5NwFio4S_Ej" role="37wK5m">
                                    <ref role="3cqZAo" node="5NwFio4S_Fc" resolve="key" />
                                  </node>
                                  <node concept="37vLTw" id="5NwFio4S_Ek" role="37wK5m">
                                    <ref role="3cqZAo" node="5NwFio4S_Fe" resolve="value" />
                                  </node>
                                  <node concept="37vLTw" id="5NwFio4S_El" role="37wK5m">
                                    <ref role="3cqZAo" node="5NwFio4S_Fg" resolve="additionalParameters" />
                                  </node>
                                </node>
                              </node>
                            </node>
                            <node concept="3uVAMA" id="5NwFio4S_Em" role="1zxBo5">
                              <node concept="XOnhg" id="5NwFio4S_Eu" role="1zc67B">
                                <property role="3TUv4t" value="false" />
                                <property role="TrG5h" value="e" />
                                <node concept="nSUau" id="xvs04dIfLy" role="1tU5fm">
                                  <node concept="3uibUv" id="5NwFio4S_Ev" role="nSUat">
                                    <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
                                  </node>
                                </node>
                              </node>
                              <node concept="3clFbS" id="5NwFio4S_En" role="1zc67A">
                                <node concept="3clFbF" id="1v1P0T11DLn" role="3cqZAp">
                                  <node concept="2OqwBi" id="1v1P0T11E4J" role="3clFbG">
                                    <node concept="37vLTw" id="1v1P0T11DLg" role="2Oq$k0">
                                      <ref role="3cqZAo" node="1v1P0T11D1V" resolve="ex" />
                                    </node>
                                    <node concept="liA8E" id="1v1P0T11E8Q" role="2OqNvi">
                                      <ref role="37wK5l" to="18ew:~Reference.set(java.lang.Object)" resolve="set" />
                                      <node concept="37vLTw" id="1v1P0T11Etm" role="37wK5m">
                                        <ref role="3cqZAo" node="5NwFio4S_Eu" resolve="e" />
                                      </node>
                                    </node>
                                  </node>
                                </node>
                              </node>
                            </node>
                          </node>
                        </node>
                        <node concept="2AHcQZ" id="5NwFio4S_Ew" role="2AJF6D">
                          <ref role="2AI5Lk" to="wyt6:~Override" resolve="Override" />
                        </node>
                      </node>
                    </node>
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbF" id="5NwFio4S_Ex" role="3cqZAp">
              <node concept="2OqwBi" id="5NwFio4S_Ey" role="3clFbG">
                <node concept="2YIFZM" id="5NwFio4S_Ez" role="2Oq$k0">
                  <ref role="37wK5l" to="xygl:~ProgressManager.getInstance()" resolve="getInstance" />
                  <ref role="1Pybhc" to="xygl:~ProgressManager" resolve="ProgressManager" />
                </node>
                <node concept="liA8E" id="5NwFio4S_E$" role="2OqNvi">
                  <ref role="37wK5l" to="xygl:~ProgressManager.run(com.intellij.openapi.progress.Task)" resolve="run" />
                  <node concept="37vLTw" id="5NwFio4S_E_" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_DX" resolve="task" />
                  </node>
                </node>
              </node>
            </node>
            <node concept="3clFbJ" id="5NwFio4S_EA" role="3cqZAp">
              <node concept="3clFbS" id="5NwFio4S_EB" role="3clFbx">
                <node concept="YS8fn" id="5NwFio4S_EC" role="3cqZAp">
                  <node concept="2OqwBi" id="1v1P0T11FOv" role="YScLw">
                    <node concept="37vLTw" id="1v1P0T14FRI" role="2Oq$k0">
                      <ref role="3cqZAo" node="1v1P0T11D1V" resolve="ex" />
                    </node>
                    <node concept="liA8E" id="1v1P0T11FUB" role="2OqNvi">
                      <ref role="37wK5l" to="18ew:~Reference.get()" resolve="get" />
                    </node>
                  </node>
                </node>
              </node>
              <node concept="3fqX7Q" id="1v1P0T11F_u" role="3clFbw">
                <node concept="2OqwBi" id="1v1P0T11F_w" role="3fr31v">
                  <node concept="37vLTw" id="1v1P0T14FYa" role="2Oq$k0">
                    <ref role="3cqZAo" node="1v1P0T11D1V" resolve="ex" />
                  </node>
                  <node concept="liA8E" id="1v1P0T11F_y" role="2OqNvi">
                    <ref role="37wK5l" to="18ew:~Reference.isNull()" resolve="isNull" />
                  </node>
                </node>
              </node>
            </node>
          </node>
          <node concept="1Wc70l" id="5NwFio4S_EL" role="3clFbw">
            <node concept="3y3z36" id="5NwFio4S_EM" role="3uHU7B">
              <node concept="37vLTw" id="5NwFio4S_EN" role="3uHU7B">
                <ref role="3cqZAo" node="5NwFio4S_DL" resolve="application" />
              </node>
              <node concept="10Nm6u" id="5NwFio4S_EO" role="3uHU7w" />
            </node>
            <node concept="2OqwBi" id="5qoUO7bbgtH" role="3uHU7w">
              <node concept="37vLTw" id="5qoUO7bbgtK" role="2Oq$k0">
                <ref role="3cqZAo" node="5NwFio4S_DL" resolve="application" />
              </node>
              <node concept="liA8E" id="5qoUO7bbgtL" role="2OqNvi">
                <ref role="37wK5l" to="bd8o:~Application.isDispatchThread()" resolve="isDispatchThread" />
              </node>
            </node>
          </node>
          <node concept="9aQIb" id="5NwFio4S_EX" role="9aQIa">
            <node concept="3clFbS" id="5NwFio4S_EY" role="9aQI4">
              <node concept="3clFbF" id="5NwFio4S_EZ" role="3cqZAp">
                <node concept="2YIFZM" id="5NwFio4S_F0" role="3clFbG">
                  <ref role="1Pybhc" to="dtmf:~GitConfigUtil" resolve="GitConfigUtil" />
                  <ref role="37wK5l" to="dtmf:~GitConfigUtil.setValue(com.intellij.openapi.project.Project,com.intellij.openapi.vfs.VirtualFile,java.lang.String,java.lang.String,java.lang.String...)" resolve="setValue" />
                  <node concept="37vLTw" id="5NwFio4S_F1" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_F8" resolve="project" />
                  </node>
                  <node concept="37vLTw" id="5NwFio4S_F2" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_Fa" resolve="root" />
                  </node>
                  <node concept="37vLTw" id="5NwFio4S_F3" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_Fc" resolve="key" />
                  </node>
                  <node concept="37vLTw" id="5NwFio4S_F4" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_Fe" resolve="value" />
                  </node>
                  <node concept="37vLTw" id="5NwFio4S_F5" role="37wK5m">
                    <ref role="3cqZAo" node="5NwFio4S_Fg" resolve="additionalParameters" />
                  </node>
                </node>
              </node>
            </node>
          </node>
        </node>
      </node>
      <node concept="3Tm1VV" id="5NwFio4S_F6" role="1B3o_S" />
      <node concept="3cqZAl" id="5NwFio4S_F7" role="3clF45" />
      <node concept="37vLTG" id="5NwFio4S_F8" role="3clF46">
        <property role="TrG5h" value="project" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_F9" role="1tU5fm">
          <ref role="3uigEE" to="4nm9:~Project" resolve="Project" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWxbAa" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="5NwFio4S_Fa" role="3clF46">
        <property role="TrG5h" value="root" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_Fb" role="1tU5fm">
          <ref role="3uigEE" to="jlff:~VirtualFile" resolve="VirtualFile" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWxc82" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="5NwFio4S_Fc" role="3clF46">
        <property role="TrG5h" value="key" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_Fd" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWxcE1" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="5NwFio4S_Fe" role="3clF46">
        <property role="TrG5h" value="value" />
        <property role="3TUv4t" value="true" />
        <node concept="3uibUv" id="5NwFio4S_Ff" role="1tU5fm">
          <ref role="3uigEE" to="wyt6:~String" resolve="String" />
        </node>
        <node concept="2AHcQZ" id="3L3twHWxdc7" role="2AJF6D">
          <ref role="2AI5Lk" to="mhfm:~NotNull" resolve="NotNull" />
        </node>
      </node>
      <node concept="37vLTG" id="5NwFio4S_Fg" role="3clF46">
        <property role="TrG5h" value="additionalParameters" />
        <property role="3TUv4t" value="true" />
        <node concept="8X2XB" id="5NwFio4S_Fh" role="1tU5fm">
          <node concept="3uibUv" id="5NwFio4S_Fi" role="8Xvag">
            <ref role="3uigEE" to="wyt6:~String" resolve="String" />
          </node>
        </node>
      </node>
      <node concept="3uibUv" id="5NwFio4S_Fj" role="Sfmx6">
        <ref role="3uigEE" to="jlcw:~VcsException" resolve="VcsException" />
      </node>
    </node>
    <node concept="3Tm1VV" id="5NwFio4S_lB" role="1B3o_S" />
  </node>
</model>

