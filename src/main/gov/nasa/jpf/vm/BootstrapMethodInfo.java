
/*
 * Copyright (C) 2014, United States Government, as represented by the
 * Administrator of the National Aeronautics and Space Administration.
 * All rights reserved.
 *
 * The Java Pathfinder core (jpf-core) platform is licensed under the
 * Apache License, Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License. You may obtain a copy of the License at
 *
 *        http://www.apache.org/licenses/LICENSE-2.0.
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package gov.nasa.jpf.vm;

/**
 * Captures information about bootstrap methods used by invokedynamic.
 *
 * @author Nastaran Shafiei
 */
public class BootstrapMethodInfo {

  int lambdaRefKind;

  // Method containing the lambda body.
  MethodInfo lambdaBody;

  // Class containing the lambda expression.
  ClassInfo enclosingClass;

  // Descriptor of the SAM declared within the functional interface.
  String samDescriptor;

  String bmArg;

  public enum BMType {
    STRING_CONCATENATION,
    LAMBDA_EXPRESSION,
    SERIALIZABLE_LAMBDA_EXPRESSION,
    UNSUPPORTED
  }

  BMType bmType;

  public BootstrapMethodInfo(int lambdaRefKind, ClassInfo enclosingClass,
                             MethodInfo lambdaBody, String samDescriptor,
                             String bmArg, BMType bmType) {
    this.lambdaRefKind = lambdaRefKind;
    this.enclosingClass = enclosingClass;
    this.lambdaBody = lambdaBody;
    this.samDescriptor = samDescriptor;
    this.bmArg = bmArg;
    this.bmType = bmType;
  }

  /**
   * Constructor for bootstrap methods that are not supported by JPF.
   */
  public BootstrapMethodInfo(ClassInfo enclosingClass, int[] cpArgs) {
    this.enclosingClass = enclosingClass;
    this.bmType = BMType.UNSUPPORTED;
  }

  @Override
  public String toString() {
    String className = (enclosingClass != null)
        ? enclosingClass.getName()
        : "unknown";

    if (bmType == BMType.UNSUPPORTED) {
      return "BootstrapMethodInfo[" + className
          + ", unsupported bootstrap method]";
    }

    String methodName = (lambdaBody != null)
        ? lambdaBody.getBaseName()
        : "unknown";

    return "BootstrapMethodInfo[" + className + "."
        + methodName
        + "[SAM descriptor:" + samDescriptor + "]]";
  }

  public MethodInfo getLambdaBody() {
    return lambdaBody;
  }

  public String getSamDescriptor() {
    return samDescriptor;
  }

  public int getLambdaRefKind() {
    return lambdaRefKind;
  }

  public String getBmArg() {
    return bmArg;
  }

  public BMType getBmType() {
    return bmType;
  }
}
