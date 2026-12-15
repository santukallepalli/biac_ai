import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorbusesComponent } from './vendorbuses.component';

describe('VendorbusesComponent', () => {
  let component: VendorbusesComponent;
  let fixture: ComponentFixture<VendorbusesComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorbusesComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorbusesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
