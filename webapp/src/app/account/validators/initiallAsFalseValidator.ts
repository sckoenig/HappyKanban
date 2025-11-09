/**
 * A Validator that can show the current state as invalid
 * @param targetKey the key of the first formControl
 * @param toMatchKey the key of the second formControl
 */
import {FormControl} from "@angular/forms";

export function initialAsFalse(isInvalid: boolean):any {
  return (control: FormControl): {[key: string]: any}|null => {
    if (isInvalid) {
      control.markAsTouched()
      if (!control.dirty) {
        return {'initialAsFalse': true};
      }
    }
    return null;
  };
}
