import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorbusesFormComponent } from './vendorbuses-form.component';

describe('VendorbusesFormComponent', () => {
  let component: VendorbusesFormComponent;
  let fixture: ComponentFixture<VendorbusesFormComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorbusesFormComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorbusesFormComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
