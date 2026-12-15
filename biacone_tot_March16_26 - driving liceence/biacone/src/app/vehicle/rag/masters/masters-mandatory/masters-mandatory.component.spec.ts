import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersMandatoryComponent } from './masters-mandatory.component';

describe('MastersMandatoryComponent', () => {
  let component: MastersMandatoryComponent;
  let fixture: ComponentFixture<MastersMandatoryComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersMandatoryComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersMandatoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
