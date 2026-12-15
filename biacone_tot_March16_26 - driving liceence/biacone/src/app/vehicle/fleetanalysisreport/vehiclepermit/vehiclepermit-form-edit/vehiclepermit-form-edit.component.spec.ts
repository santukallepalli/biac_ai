import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VehiclepermitFormEditComponent } from './vehiclepermit-form-edit.component';

describe('VehiclepermitFormEditComponent', () => {
  let component: VehiclepermitFormEditComponent;
  let fixture: ComponentFixture<VehiclepermitFormEditComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VehiclepermitFormEditComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VehiclepermitFormEditComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
