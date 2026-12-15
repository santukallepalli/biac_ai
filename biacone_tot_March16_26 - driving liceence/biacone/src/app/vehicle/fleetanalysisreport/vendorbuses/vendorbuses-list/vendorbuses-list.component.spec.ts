import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { VendorbusesListComponent } from './vendorbuses-list.component';

describe('VendorbusesListComponent', () => {
  let component: VendorbusesListComponent;
  let fixture: ComponentFixture<VendorbusesListComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ VendorbusesListComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(VendorbusesListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
