/**
 * A Validator to validate whether the value of two formControls are equal
 * @param targetKey the key of the first formControl
 * @param toMatchKey the key of the second formControl
 */
import {FormControl} from "@angular/forms";

export function equalValueValidator(toMatch: FormControl):any {
  return (control: FormControl): {[key: string]: any}|null => {
    if (toMatch.touched) {
      const isMatch = control.value === toMatch.value;
      if (!isMatch) {
        return {'equalValue': true};
      }
    }
    return null;
  };
}
