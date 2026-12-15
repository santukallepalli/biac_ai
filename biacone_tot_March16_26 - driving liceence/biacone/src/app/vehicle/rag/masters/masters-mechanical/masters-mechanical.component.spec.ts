import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { MastersMechanicalComponent } from './masters-mechanical.component';

describe('MastersMechanicalComponent', () => {
  let component: MastersMechanicalComponent;
  let fixture: ComponentFixture<MastersMechanicalComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ MastersMechanicalComponent ]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(MastersMechanicalComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
